package com.technopigcrown;

import com.sun.net.httpserver.HttpServer;
import net.kyori.adventure.resource.ResourcePackInfo;
import net.kyori.adventure.resource.ResourcePackRequest;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.UUID;
import java.util.concurrent.Executors;

public final class ResourcePackServer {

    private static final String PACK_FILENAME = "technopigcrown-pack.zip";
    private static final String PACK_ENDPOINT = "/" + PACK_FILENAME;

    private final TechnoPigCrownPlugin plugin;
    private final Messages messages;
    private HttpServer httpServer;
    private byte[] packBytes;
    private String packSha1Hex;
    private UUID packUuid;
    private String externalUrl;
    private String configuredPublicHost;
    private int embeddedPort;
    private boolean active;

    public ResourcePackServer(TechnoPigCrownPlugin plugin, Messages messages) {
        this.plugin = plugin;
        this.messages = messages;
    }

    public void start() {
        stop();

        if (!plugin.getConfig().getBoolean("resource-pack.enabled", true)) {
            plugin.getLogger().info("Server Resource Pack is disabled in config.yml.");
            return;
        }

        Path packPath = plugin.getDataFolder().toPath().resolve(PACK_FILENAME);
        boolean useCustomFile = plugin.getConfig().getBoolean("resource-pack.use-custom-pack-file", false);

        try {
            Files.createDirectories(plugin.getDataFolder().toPath());
            if (!useCustomFile || !Files.exists(packPath)) {
                try (InputStream in = plugin.getResource(PACK_FILENAME)) {
                    if (in == null) {
                        plugin.getLogger().severe("Bundled resource " + PACK_FILENAME + " not found in JAR!");
                        return;
                    }
                    Files.copy(in, packPath, StandardCopyOption.REPLACE_EXISTING);
                }
            }

            this.packBytes = Files.readAllBytes(packPath);
            byte[] sha1 = MessageDigest.getInstance("SHA-1").digest(this.packBytes);
            this.packSha1Hex = HexFormat.of().formatHex(sha1);
            this.packUuid = UUID.nameUUIDFromBytes(sha1);
        } catch (IOException | NoSuchAlgorithmException e) {
            plugin.getLogger().severe("Failed to prepare resource pack: " + e.getMessage());
            return;
        }

        String extUrl = plugin.getConfig().getString("resource-pack.external-url", "").trim();
        if (!extUrl.isEmpty()) {
            this.externalUrl = extUrl;
            this.configuredPublicHost = null;
            this.active = true;
            plugin.getLogger().info("Resource Pack configured via external URL: " + this.externalUrl + " (SHA-1: " + this.packSha1Hex + ")");
            return;
        }

        if (!plugin.getConfig().getBoolean("resource-pack.embedded-server.enabled", true)) {
            plugin.getLogger().warning("Resource Pack is enabled, but external-url is empty and embedded-server is disabled.");
            return;
        }

        String bindAddress = plugin.getConfig().getString("resource-pack.embedded-server.bind-address", "0.0.0.0");
        int port = plugin.getConfig().getInt("resource-pack.embedded-server.port", 8085);
        String publicHost = plugin.getConfig().getString("resource-pack.embedded-server.public-host", "auto").trim();

        try {
            HttpServer server = HttpServer.create(new InetSocketAddress(bindAddress, port), 0);
            server.createContext(PACK_ENDPOINT, exchange -> {
                if (!"GET".equalsIgnoreCase(exchange.getRequestMethod()) && !"HEAD".equalsIgnoreCase(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(405, -1);
                    exchange.close();
                    return;
                }
                byte[] bytes = this.packBytes;
                exchange.getResponseHeaders().set("Content-Type", "application/zip");
                exchange.getResponseHeaders().set("Cache-Control", "no-cache");
                if ("HEAD".equalsIgnoreCase(exchange.getRequestMethod())) {
                    exchange.sendResponseHeaders(200, -1);
                } else {
                    exchange.sendResponseHeaders(200, bytes.length);
                    try (OutputStream out = exchange.getResponseBody()) {
                        out.write(bytes);
                    }
                }
                exchange.close();
            });
            server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
            server.start();

            this.httpServer = server;
            this.externalUrl = null;
            this.embeddedPort = port;
            this.configuredPublicHost = publicHost.isEmpty() ? "auto" : publicHost;
            this.active = true;

            plugin.getLogger().info("Embedded Resource Pack HTTP server listening on " + bindAddress + ":" + port + " (SHA-1: " + this.packSha1Hex + ")");
            if ("auto".equalsIgnoreCase(this.configuredPublicHost)) {
                plugin.getLogger().info("public-host=auto: each player receives the pack via the host they connected to.");
            } else {
                plugin.getLogger().info("Resource Pack URL: http://" + formatHostForUri(this.configuredPublicHost) + ":" + port + PACK_ENDPOINT);
            }
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to start embedded Resource Pack HTTP server on port " + port + ": " + e.getMessage());
        }
    }

    public void stop() {
        this.active = false;
        if (this.httpServer != null) {
            this.httpServer.stop(0);
            this.httpServer = null;
        }
    }

    public boolean isActive() {
        return this.active && this.packSha1Hex != null;
    }

    private String resolvePackUrlFor(Player player) {
        if (this.externalUrl != null && !this.externalUrl.isEmpty()) {
            return this.externalUrl;
        }
        String host = this.configuredPublicHost;
        if (host == null || host.isEmpty() || "auto".equalsIgnoreCase(host)) {
            InetSocketAddress virtualHost = player.getVirtualHost();
            if (virtualHost != null && virtualHost.getHostString() != null && !virtualHost.getHostString().isBlank()) {
                host = virtualHost.getHostString();
            } else {
                host = "127.0.0.1";
            }
        }
        return "http://" + formatHostForUri(host) + ":" + this.embeddedPort + PACK_ENDPOINT;
    }

    private static String formatHostForUri(String host) {
        String trimmed = host.trim();
        if (trimmed.contains(":") && !trimmed.startsWith("[")) {
            return "[" + trimmed + "]";
        }
        return trimmed;
    }

    public void sendToPlayer(Player player) {
        if (!isActive() || !player.isOnline()) {
            return;
        }

        String url = resolvePackUrlFor(player);
        boolean required = plugin.getConfig().getBoolean("resource-pack.required", false);
        Component prompt = messages.getResourcePackPrompt(player);

        ResourcePackInfo info = ResourcePackInfo.resourcePackInfo()
                .id(this.packUuid)
                .uri(URI.create(url))
                .hash(this.packSha1Hex)
                .build();

        ResourcePackRequest request = ResourcePackRequest.resourcePackRequest()
                .packs(info)
                .required(required)
                .prompt(prompt)
                .build();

        player.sendResourcePacks(request);
    }
}
