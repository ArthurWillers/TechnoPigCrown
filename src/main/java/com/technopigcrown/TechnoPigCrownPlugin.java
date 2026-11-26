package com.technopigcrown;

import com.mojang.brigadier.Command;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.List;

public final class TechnoPigCrownPlugin extends JavaPlugin {

    private Messages messages;
    private ResourcePackServer resourcePackServer;
    private CrownManager crownManager;
    private BukkitTask syncTask;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        this.messages = new Messages(this);
        this.resourcePackServer = new ResourcePackServer(this, this.messages);
        this.resourcePackServer.start();

        this.crownManager = new CrownManager(this);
        this.crownManager.scanLoadedWorlds();

        getServer().getPluginManager().registerEvents(
                new PigListener(this, this.crownManager, this.resourcePackServer),
                this
        );

        // Lightweight periodic check to catch saddles applied via dispensers or commands.
        this.syncTask = Bukkit.getScheduler().runTaskTimer(this, this.crownManager::syncSaddlesInLoadedWorlds, 20L, 10L);

        registerCommands();

        getLogger().info("TechnoPigCrown enabled!");
    }

    @Override
    public void onDisable() {
        if (this.syncTask != null) {
            this.syncTask.cancel();
            this.syncTask = null;
        }
        if (this.resourcePackServer != null) {
            this.resourcePackServer.stop();
        }
        getLogger().info("TechnoPigCrown disabled.");
    }

    private void registerCommands() {
        getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            var root = Commands.literal("technopigcrown")
                    .executes(ctx -> {
                        CommandSender sender = ctx.getSource().getSender();
                        sender.sendMessage(messages.get(sender, "usage"));
                        return Command.SINGLE_SUCCESS;
                    })
                    .then(Commands.literal("reload")
                            .requires(src -> src.getSender().hasPermission("technopigcrown.admin"))
                            .executes(ctx -> {
                                CommandSender sender = ctx.getSource().getSender();
                                reloadConfig();
                                resourcePackServer.start();
                                crownManager.reloadSettings();
                                crownManager.scanLoadedWorlds();
                                sender.sendMessage(messages.get(sender, "reloaded"));
                                return Command.SINGLE_SUCCESS;
                            }))
                    .then(Commands.literal("pack")
                            .executes(ctx -> {
                                CommandSender sender = ctx.getSource().getSender();
                                if (!(sender instanceof Player player)) {
                                    sender.sendMessage(messages.get(sender, "players-only"));
                                    return Command.SINGLE_SUCCESS;
                                }
                                if (!resourcePackServer.isActive()) {
                                    sender.sendMessage(messages.get(sender, "pack-disabled"));
                                    return Command.SINGLE_SUCCESS;
                                }
                                resourcePackServer.sendToPlayer(player);
                                sender.sendMessage(messages.get(sender, "pack-resent"));
                                return Command.SINGLE_SUCCESS;
                            }))
                    .build();

            event.registrar().register(root, "TechnoPigCrown commands", List.of("tpc"));
        });
    }
}
