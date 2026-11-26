package com.technopigcrown;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Locale;
import java.util.Map;

public final class Messages {

    private static final MiniMessage MM = MiniMessage.miniMessage();

    private static final Map<String, Map<String, String>> TRANSLATIONS = Map.ofEntries(
            Map.entry("en", Map.of(
                    "prompt", "<gold><bold>TechnoPigCrown</bold></gold> <gray>- Accept to see Technoblade's crown and royal cape!</gray>",
                    "usage", "<gold>Usage: /technopigcrown <reload|pack></gold>",
                    "reloaded", "<green>TechnoPigCrown reloaded!</green>",
                    "players-only", "<red>Only players can use /technopigcrown pack.</red>",
                    "pack-disabled", "<red>The Server Resource Pack is disabled in config.yml.</red>",
                    "pack-resent", "<gold>Resending the TechnoPigCrown Resource Pack...</gold>"
            )),
            Map.entry("pt", Map.of(
                    "prompt", "<gold><bold>TechnoPigCrown</bold></gold> <gray>- Aceite para ver a coroa e a capa real do Technoblade!</gray>",
                    "usage", "<gold>Uso: /technopigcrown <reload|pack></gold>",
                    "reloaded", "<green>TechnoPigCrown recarregado!</green>",
                    "players-only", "<red>Apenas jogadores podem usar /technopigcrown pack.</red>",
                    "pack-disabled", "<red>O Server Resource Pack está desativado no config.yml.</red>",
                    "pack-resent", "<gold>Reenviando o Resource Pack do TechnoPigCrown...</gold>"
            )),
            Map.entry("es", Map.of(
                    "prompt", "<gold><bold>TechnoPigCrown</bold></gold> <gray>- ¡Acepta para ver la corona y la capa real de Technoblade!</gray>",
                    "usage", "<gold>Uso: /technopigcrown <reload|pack></gold>",
                    "reloaded", "<green>¡TechnoPigCrown recargado!</green>",
                    "players-only", "<red>Solo los jugadores pueden usar /technopigcrown pack.</red>",
                    "pack-disabled", "<red>El Server Resource Pack está desactivado en config.yml.</red>",
                    "pack-resent", "<gold>Reenviando el Resource Pack de TechnoPigCrown...</gold>"
            )),
            Map.entry("fr", Map.of(
                    "prompt", "<gold><bold>TechnoPigCrown</bold></gold> <gray>- Acceptez pour voir la couronne et la cape royale de Technoblade !</gray>",
                    "usage", "<gold>Utilisation : /technopigcrown <reload|pack></gold>",
                    "reloaded", "<green>TechnoPigCrown rechargé !</green>",
                    "players-only", "<red>Seuls les joueurs peuvent utiliser /technopigcrown pack.</red>",
                    "pack-disabled", "<red>Le Server Resource Pack est désactivé dans config.yml.</red>",
                    "pack-resent", "<gold>Renvoi du Resource Pack TechnoPigCrown...</gold>"
            )),
            Map.entry("de", Map.of(
                    "prompt", "<gold><bold>TechnoPigCrown</bold></gold> <gray>- Akzeptiere, um Technoblades Krone und königlichen Umhang zu sehen!</gray>",
                    "usage", "<gold>Verwendung: /technopigcrown <reload|pack></gold>",
                    "reloaded", "<green>TechnoPigCrown neu geladen!</green>",
                    "players-only", "<red>Nur Spieler können /technopigcrown pack verwenden.</red>",
                    "pack-disabled", "<red>Das Server-Ressourcenpaket ist in config.yml deaktiviert.</red>",
                    "pack-resent", "<gold>TechnoPigCrown-Ressourcenpaket wird erneut gesendet...</gold>"
            )),
            Map.entry("it", Map.of(
                    "prompt", "<gold><bold>TechnoPigCrown</bold></gold> <gray>- Accetta per vedere la corona e il mantello reale di Technoblade!</gray>",
                    "usage", "<gold>Uso: /technopigcrown <reload|pack></gold>",
                    "reloaded", "<green>TechnoPigCrown ricaricato!</green>",
                    "players-only", "<red>Solo i giocatori possono usare /technopigcrown pack.</red>",
                    "pack-disabled", "<red>Il Server Resource Pack è disabilitato in config.yml.</red>",
                    "pack-resent", "<gold>Reinvio del Resource Pack di TechnoPigCrown...</gold>"
            )),
            Map.entry("ru", Map.of(
                    "prompt", "<gold><bold>TechnoPigCrown</bold></gold> <gray>- Примите, чтобы увидеть корону и королевский плащ Technoblade!</gray>",
                    "usage", "<gold>Использование: /technopigcrown <reload|pack></gold>",
                    "reloaded", "<green>TechnoPigCrown перезагружен!</green>",
                    "players-only", "<red>Только игроки могут использовать /technopigcrown pack.</red>",
                    "pack-disabled", "<red>Серверный ресурспак отключён в config.yml.</red>",
                    "pack-resent", "<gold>Повторная отправка ресурспака TechnoPigCrown...</gold>"
            )),
            Map.entry("zh", Map.of(
                    "prompt", "<gold><bold>TechnoPigCrown</bold></gold> <gray>- 接受以查看 Technoblade 的皇冠和皇家披风！</gray>",
                    "usage", "<gold>用法：/technopigcrown <reload|pack></gold>",
                    "reloaded", "<green>TechnoPigCrown 已重新加载！</green>",
                    "players-only", "<red>只有玩家可以使用 /technopigcrown pack。</red>",
                    "pack-disabled", "<red>服务器资源包已在 config.yml 中禁用。</red>",
                    "pack-resent", "<gold>正在重新发送 TechnoPigCrown 资源包...</gold>"
            )),
            Map.entry("ja", Map.of(
                    "prompt", "<gold><bold>TechnoPigCrown</bold></gold> <gray>- 承諾して Technoblade の王冠とマントを表示します！</gray>",
                    "usage", "<gold>使用法: /technopigcrown <reload|pack></gold>",
                    "reloaded", "<green>TechnoPigCrown を再読み込みしました！</green>",
                    "players-only", "<red>/technopigcrown pack はプレイヤーのみ使用できます。</red>",
                    "pack-disabled", "<red>config.yml でサーバーリソースパックが無効になっています。</red>",
                    "pack-resent", "<gold>TechnoPigCrown リソースパックを再送信しています...</gold>"
            )),
            Map.entry("ko", Map.of(
                    "prompt", "<gold><bold>TechnoPigCrown</bold></gold> <gray>- 수락하여 Technoblade의 왕관과 망토를 확인하세요!</gray>",
                    "usage", "<gold>사용법: /technopigcrown <reload|pack></gold>",
                    "reloaded", "<green>TechnoPigCrown을 다시 불러왔습니다!</green>",
                    "players-only", "<red>플레이어만 /technopigcrown pack을 사용할 수 있습니다.</red>",
                    "pack-disabled", "<red>config.yml에서 서버 리소스 팩이 비활성화되어 있습니다.</red>",
                    "pack-resent", "<gold>TechnoPigCrown 리소스 팩을 다시 전송하는 중...</gold>"
            ))
    );

    private final TechnoPigCrownPlugin plugin;

    public Messages(TechnoPigCrownPlugin plugin) {
        this.plugin = plugin;
    }

    public Component get(CommandSender sender, String key) {
        String lang = resolveLanguage(sender);
        String raw = TRANSLATIONS.getOrDefault(lang, TRANSLATIONS.get("en"))
                .getOrDefault(key, TRANSLATIONS.get("en").getOrDefault(key, key));
        return MM.deserialize(raw);
    }

    public Component getResourcePackPrompt(Player player) {
        String configured = plugin.getConfig().getString("resource-pack.prompt", "auto").trim();
        if (!configured.isEmpty() && !"auto".equalsIgnoreCase(configured)) {
            return MM.deserialize(configured);
        }
        return get(player, "prompt");
    }

    private String resolveLanguage(CommandSender sender) {
        String configured = plugin.getConfig().getString("language", "auto").trim().toLowerCase(Locale.ROOT);
        if (!configured.isEmpty() && !"auto".equals(configured)) {
            String normalized = normalizeCode(configured);
            if (TRANSLATIONS.containsKey(normalized)) {
                return normalized;
            }
        }
        if (sender instanceof Player player) {
            Locale locale = player.locale();
            String code = normalizeCode(locale.getLanguage());
            if (TRANSLATIONS.containsKey(code)) {
                return code;
            }
        }
        return "en";
    }

    private static String normalizeCode(String code) {
        int sep = code.indexOf('_');
        if (sep < 0) {
            sep = code.indexOf('-');
        }
        String base = sep > 0 ? code.substring(0, sep) : code;
        return base.toLowerCase(Locale.ROOT);
    }
}
