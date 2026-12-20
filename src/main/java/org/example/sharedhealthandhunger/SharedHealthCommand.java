package org.example.sharedhealthandhunger;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Obsługa komendy /sharedhealth (alias /sh) wraz z kompletnym TabCompleterem,
 * systemem pomocy /sh help wzorowanym na WorldReset oraz obsługą języka per-gracz i globalnego.
 */
public class SharedHealthCommand implements CommandExecutor, TabCompleter {

    private static final String[] TOGGLE_OPTIONS = {
            "health", "food", "effects", "actionbar", "attackerfeeldamage", "respawn"
    };
    private static final String[] SET_OPTIONS = {
            "maxhealth", "hungermult"
    };
    private static final String[] LANG_CODES = {
            "en", "de", "pl"
    };
    private static final String[] HELP_TOPICS = {
            "respawn", "reload", "sync", "language", "languageall", "toggle", "set", "help"
    };

    private final Main plugin;

    public SharedHealthCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String @NotNull [] args) {
        LanguageManager lm = plugin.getLanguageManager();

        if (args.length < 1) {
            sendFullHelp(sender);
            return true;
        }

        String mainArg = args[0].toLowerCase(Locale.ROOT);

        switch (mainArg) {
            case "help", "?" -> {
                if (args.length >= 2) {
                    String topic = args[1].toLowerCase(Locale.ROOT);
                    String helpLine = getHelpForCommand(sender, topic);
                    if (helpLine != null) {
                        String lang = lm.getSenderLang(sender);
                        String title = getHelpTopicTitle(topic, lang);
                        sender.sendMessage(lm.getRawComponentFormatted(sender, "help-topic-header", Map.of("{topic}", title)));
                        for (String line : helpLine.split("\n")) {
                            sender.sendMessage(lm.deserialize(line));
                        }
                        sender.sendMessage(lm.getRawComponent(sender, "help-footer"));
                    } else {
                        lm.sendFormatted(sender, "unknown-command", Map.of("{cmd}", topic));
                    }
                } else {
                    sendFullHelp(sender);
                }
            }
            case "respawn" -> {
                if (!hasPerm(sender, "sharedhealth.respawn")) {
                    sendNoPerm(sender, "sharedhealth.respawn");
                    return true;
                }
                plugin.resetGame();
            }
            case "reload" -> {
                if (!hasPerm(sender, "sharedhealth.reload")) {
                    sendNoPerm(sender, "sharedhealth.reload");
                    return true;
                }
                plugin.reloadPlugin();
                lm.sendMessage(sender, "reload-success");
            }
            case "sync" -> {
                if (!hasPerm(sender, "sharedhealth.sync")) {
                    sendNoPerm(sender, "sharedhealth.sync");
                    return true;
                }
                plugin.syncAllTeamStats();
                double hp = plugin.getConfigManager().getMaxHealth();
                lm.sendFormatted(sender, "sync-success", Map.of(
                        "{health}", String.format(Locale.US, "%.1f", hp),
                        "{food}", "20"
                ));
            }
            case "language", "lang" -> {
                if (!(sender instanceof Player player)) {
                    lm.sendMessage(sender, "language-only-players");
                    return true;
                }
                if (args.length < 2) {
                    String current = lm.getSenderLang(player);
                    String next = lm.getNextLanguage(current);
                    lm.setPlayerLanguage(player.getUniqueId(), next);
                    lm.sendFormatted(player, "language-changed", Map.of("{lang}", next.toUpperCase(Locale.ROOT)));
                    return true;
                }
                String newLang = args[1].toLowerCase(Locale.ROOT);
                if (lm.isSupportedLanguage(newLang)) {
                    lm.setPlayerLanguage(player.getUniqueId(), newLang);
                    lm.sendFormatted(player, "language-changed", Map.of("{lang}", newLang.toUpperCase(Locale.ROOT)));
                } else {
                    lm.sendMessage(player, "language-invalid");
                }
            }
            case "languageall", "langall" -> {
                if (!hasPerm(sender, "sharedhealth.language.all")) {
                    sendNoPerm(sender, "sharedhealth.language.all");
                    return true;
                }
                if (args.length < 2) {
                    String current = lm.getCurrentLanguage();
                    String next = lm.getNextLanguage(current);
                    lm.setGlobalLanguage(next);
                    lm.sendFormatted(sender, "language-all-changed", Map.of("{lang}", next.toUpperCase(Locale.ROOT)));
                    return true;
                }
                String newLang = args[1].toLowerCase(Locale.ROOT);
                if (lm.isSupportedLanguage(newLang)) {
                    lm.setGlobalLanguage(newLang);
                    lm.sendFormatted(sender, "language-all-changed", Map.of("{lang}", newLang.toUpperCase(Locale.ROOT)));
                } else {
                    lm.sendMessage(sender, "language-invalid");
                }
            }
            case "toggle" -> {
                if (args.length < 2) {
                    sender.sendMessage(lm.getComponent(sender, "usage-toggle"));
                    return true;
                }
                String subArg = args[1].toLowerCase(Locale.ROOT);
                if (!isKnownToggleOption(subArg)) {
                    lm.sendFormatted(sender, "unknown-command", Map.of("{cmd}", "toggle " + subArg));
                    return true;
                }
                String permRequired = "sharedhealth.toggle." + subArg;
                if (!hasPerm(sender, permRequired) && !hasPerm(sender, "sharedhealth.toggle.*")) {
                    sendNoPerm(sender, permRequired);
                    return true;
                }

                boolean displayState;
                ConfigManager cfg = plugin.getConfigManager();
                switch (subArg) {
                    case "health" -> {
                        displayState = !cfg.isEnabledHealth();
                        cfg.setEnabledHealth(displayState);
                        if (displayState) plugin.syncAllToLowestHealth();
                    }
                    case "food" -> {
                        displayState = !cfg.isEnabledFood();
                        cfg.setEnabledFood(displayState);
                        if (displayState) plugin.syncAllToLowestFood();
                    }
                    case "effects" -> {
                        displayState = !cfg.isEnabledEffects();
                        cfg.setEnabledEffects(displayState);
                    }
                    case "actionbar" -> {
                        displayState = !cfg.isEnabledActionBar();
                        cfg.setEnabledActionBar(displayState);
                    }
                    case "attackerfeeldamage" -> {
                        boolean newIgnoreAttacker = !cfg.isIgnoreAttacker();
                        cfg.setIgnoreAttacker(newIgnoreAttacker);
                        // true w komunikacie oznacza, ze atakujacy CZUJE obrazenia (czyli ignore-attacker = false)
                        displayState = !newIgnoreAttacker;
                    }
                    case "respawn" -> {
                        displayState = !cfg.isRespawnSpectator();
                        cfg.setRespawnSpectator(displayState);
                    }
                    default -> {
                        lm.sendFormatted(sender, "unknown-command", Map.of("{cmd}", "toggle " + subArg));
                        return true;
                    }
                }

                String key = displayState ? "toggle-on" : "toggle-off";
                lm.sendFormatted(sender, key, Map.of("{option}", subArg));
            }
            case "set" -> {
                if (args.length < 3) {
                    sender.sendMessage(lm.getComponent(sender, "usage-set"));
                    return true;
                }
                String subArg = args[1].toLowerCase(Locale.ROOT);
                if (!subArg.equals("maxhealth") && !subArg.equals("hungermult")) {
                    lm.sendFormatted(sender, "unknown-command", Map.of("{cmd}", "set " + subArg));
                    return true;
                }
                String permRequired = "sharedhealth.set." + subArg;
                if (!hasPerm(sender, permRequired) && !hasPerm(sender, "sharedhealth.set.*")) {
                    sendNoPerm(sender, permRequired);
                    return true;
                }

                double value;
                try {
                    value = Double.parseDouble(args[2]);
                } catch (NumberFormatException e) {
                    lm.sendMessage(sender, "invalid-number");
                    return true;
                }

                if (!Double.isFinite(value)) {
                    lm.sendMessage(sender, "invalid-number");
                    return true;
                }

                ConfigManager cfg = plugin.getConfigManager();
                if (subArg.equals("maxhealth")) {
                    if (value < ConfigManager.MIN_MAX_HEALTH || value > ConfigManager.MAX_MAX_HEALTH) {
                        lm.sendFormatted(sender, "invalid-range", Map.of(
                                "{option}", "maxhealth",
                                "{min}", String.format(Locale.US, "%.1f", ConfigManager.MIN_MAX_HEALTH),
                                "{max}", String.format(Locale.US, "%.1f", ConfigManager.MAX_MAX_HEALTH)
                        ));
                        return true;
                    }
                    cfg.setMaxHealth(value);
                    plugin.applyMaxValuesToOnlinePlayers();
                    lm.sendFormatted(sender, "set-value", Map.of(
                            "{option}", "Max Health",
                            "{value}", String.format(Locale.US, "%.1f", cfg.getMaxHealth())
                    ));
                } else {
                    if (value < ConfigManager.MIN_HUNGER_MULT || value > ConfigManager.MAX_HUNGER_MULT) {
                        lm.sendFormatted(sender, "invalid-range", Map.of(
                                "{option}", "hungermult",
                                "{min}", String.format(Locale.US, "%.1f", ConfigManager.MIN_HUNGER_MULT),
                                "{max}", String.format(Locale.US, "%.1f", ConfigManager.MAX_HUNGER_MULT)
                        ));
                        return true;
                    }
                    cfg.setHungerLossMultiplier(value);
                    lm.sendFormatted(sender, "set-value", Map.of(
                            "{option}", "Hunger Multiplier",
                            "{value}", String.format(Locale.US, "%.2f", cfg.getHungerLossMultiplier())
                    ));
                }
            }
            default -> lm.sendFormatted(sender, "unknown-command", Map.of("{cmd}", mainArg));
        }

        return true;
    }

    private void sendNoPerm(CommandSender sender, String permission) {
        plugin.getLanguageManager().sendFormatted(sender, "no-permission", Map.of("{permission}", permission));
    }

    private void sendFullHelp(CommandSender sender) {
        LanguageManager lm = plugin.getLanguageManager();
        sender.sendMessage(lm.getRawComponent(sender, "help-header"));

        boolean showGame = hasPerm(sender, "sharedhealth.respawn")
                || hasPerm(sender, "sharedhealth.sync")
                || hasAnyTogglePerm(sender)
                || hasAnySetPerm(sender);

        if (showGame) {
            sender.sendMessage(lm.getRawComponent(sender, "help-section-game"));
            if (hasPerm(sender, "sharedhealth.respawn")) sender.sendMessage(lm.getRawComponent(sender, "usage-respawn"));
            if (hasPerm(sender, "sharedhealth.sync")) sender.sendMessage(lm.getRawComponent(sender, "usage-sync"));
            if (hasAnyTogglePerm(sender)) sender.sendMessage(lm.getRawComponent(sender, "usage-toggle"));
            if (hasAnySetPerm(sender)) sender.sendMessage(lm.getRawComponent(sender, "usage-set"));
            sender.sendMessage(lm.deserialize(""));
        }

        sender.sendMessage(lm.getRawComponent(sender, "help-section-system"));
        sender.sendMessage(lm.getRawComponent(sender, "usage-language"));
        if (hasPerm(sender, "sharedhealth.language.all")) sender.sendMessage(lm.getRawComponent(sender, "usage-languageall"));
        if (hasPerm(sender, "sharedhealth.reload")) sender.sendMessage(lm.getRawComponent(sender, "usage-reload"));
        sender.sendMessage(lm.getRawComponent(sender, "usage-help"));

        sender.sendMessage(lm.getRawComponent(sender, "help-footer"));
    }

    private String getHelpTopicTitle(String topic, String lang) {
        boolean isPl = "pl".equals(lang);
        boolean isDe = "de".equals(lang);
        return switch (topic) {
            case "respawn" -> "Respawn";
            case "reload" -> "Reload";
            case "sync" -> "Sync";
            case "language", "lang" -> isPl ? "Język" : (isDe ? "Sprache" : "Language");
            case "languageall", "langall" -> isPl ? "Język Serwera" : (isDe ? "Serversprache" : "Server Language");
            case "toggle" -> "Toggle";
            case "set" -> "Set";
            case "help", "?" -> isPl ? "Pomoc" : (isDe ? "Hilfe" : "Help");
            default -> topic;
        };
    }

    private String getHelpForCommand(CommandSender sender, String cmd) {
        String lang = plugin.getLanguageManager().getSenderLang(sender);
        boolean isPl = "pl".equals(lang);
        boolean isDe = "de".equals(lang);
        return switch (cmd) {
            case "respawn" -> isPl
                    ? "&e/sh respawn &8- &7Resetuje grę, leczy graczy, usuwa efekty i przenosi na spawn."
                    : (isDe
                    ? "&e/sh respawn &8- &7Setzt das Spiel zurück, heilt alle Spieler, entfernt Effekte und teleportiert zum Spawn."
                    : "&e/sh respawn &8- &7Resets the game, heals players, clears effects, and teleports to spawn.");
            case "reload" -> isPl
                    ? "&e/sh reload &8- &7Przeładowuje plik config.yml, pliki językowe oraz zapisane języki graczy."
                    : (isDe
                    ? "&e/sh reload &8- &7Lädt config.yml, Sprachdateien und gespeicherte Spielersprachen neu."
                    : "&e/sh reload &8- &7Reloads config.yml, language files, and saved player languages.");
            case "sync" -> isPl
                    ? "&e/sh sync &8- &7Wymusza natychmiastową synchronizację pełnego życia i głodu zespołu."
                    : (isDe
                    ? "&e/sh sync &8- &7Erzwingt sofortige Synchronisation von vollem Leben und Hunger im Team."
                    : "&e/sh sync &8- &7Forces immediate synchronization of full team health and food.");
            case "language", "lang" -> isPl
                    ? "&e/sh language &6[&een|de|pl&6] &8- &7Zmień swój język komunikatów (skrót: /sh lang).\n&7  Bez argumentu przełącza cyklicznie: EN -> DE -> PL -> EN.\n&e/sh languageall &6[&een|de|pl&6] &8- &7Zmień domyślny język serwera (administrator)."
                    : (isDe
                    ? "&e/sh language &6[&een|de|pl&6] &8- &7Eigene Sprache ändern (Alias: /sh lang).\n&7  Ohne Argument wird durchgeschaltet: EN -> DE -> PL -> EN.\n&e/sh languageall &6[&een|de|pl&6] &8- &7Standard-Serversprache ändern (Administrator)."
                    : "&e/sh language &6[&een|de|pl&6] &8- &7Change your personal language (alias: /sh lang).\n&7  Without an argument it cycles: EN -> DE -> PL -> EN.\n&e/sh languageall &6[&een|de|pl&6] &8- &7Change server default language (admin).");
            case "languageall", "langall" -> isPl
                    ? "&e/sh languageall &6[&een|de|pl&6] &8- &7Zmienia domyślny język serwera w config.yml (skrót: /sh langall)."
                    : (isDe
                    ? "&e/sh languageall &6[&een|de|pl&6] &8- &7Ändert die Standard-Serversprache in config.yml (Alias: /sh langall)."
                    : "&e/sh languageall &6[&een|de|pl&6] &8- &7Changes the default server language in config.yml (alias: /sh langall).");
            case "toggle" -> isPl
                    ? "&e/sh toggle &6<opcja> &8- &7Przełącza wybraną funkcję:\n&7  health, food, effects, actionbar, attackerfeeldamage, respawn"
                    : (isDe
                    ? "&e/sh toggle &6<Option> &8- &7Schaltet eine Funktion um:\n&7  health, food, effects, actionbar, attackerfeeldamage, respawn"
                    : "&e/sh toggle &6<option> &8- &7Toggles a feature:\n&7  health, food, effects, actionbar, attackerfeeldamage, respawn");
            case "set" -> isPl
                    ? "&e/sh set maxhealth &6<1.0-1024.0> &8- &7Ustawia maksymalne życie zespołu.\n&e/sh set hungermult &6<0.0-100.0> &8- &7Ustawia mnożnik utraty głodu."
                    : (isDe
                    ? "&e/sh set maxhealth &6<1.0-1024.0> &8- &7Setzt das maximale Team-Leben.\n&e/sh set hungermult &6<0.0-100.0> &8- &7Setzt den Hunger-Multiplikator."
                    : "&e/sh set maxhealth &6<1.0-1024.0> &8- &7Sets maximum team health.\n&e/sh set hungermult &6<0.0-100.0> &8- &7Sets the hunger loss multiplier.");
            case "help", "?" -> isPl
                    ? "&e/sh help &6[&ekomenda&6] &8- &7Wyświetla pomoc (ogólną lub szczegółową dla wybranej komendy)."
                    : (isDe
                    ? "&e/sh help &6[&eBefehl&6] &8- &7Zeigt die Hilfe (allgemein oder detailliert für einen Befehl)."
                    : "&e/sh help &6[&ecommand&6] &8- &7Shows help (general or detailed for a specific command).");
            default -> null;
        };
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, String @NotNull [] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            // help, language i lang są zawsze dostępne dla wszystkich graczy (jak w WorldReset)
            completions.add("help");
            completions.add("language");
            completions.add("lang");
            if (hasPerm(sender, "sharedhealth.language.all")) completions.add("languageall");
            if (hasAnyTogglePerm(sender)) completions.add("toggle");
            if (hasAnySetPerm(sender)) completions.add("set");
            if (hasPerm(sender, "sharedhealth.respawn")) completions.add("respawn");
            if (hasPerm(sender, "sharedhealth.reload")) completions.add("reload");
            if (hasPerm(sender, "sharedhealth.sync")) completions.add("sync");
            return filterPrefix(completions, args[0]);
        } else if (args.length == 2) {
            String first = args[0].toLowerCase(Locale.ROOT);
            switch (first) {
                case "help", "?" -> {
                    Collections.addAll(completions, HELP_TOPICS);
                    return filterPrefix(completions, args[1]);
                }
                case "language", "lang" -> {
                    Collections.addAll(completions, LANG_CODES);
                    return filterPrefix(completions, args[1]);
                }
                case "languageall", "langall" -> {
                    if (hasPerm(sender, "sharedhealth.language.all")) {
                        Collections.addAll(completions, LANG_CODES);
                        return filterPrefix(completions, args[1]);
                    }
                }
                case "toggle" -> {
                    for (String opt : TOGGLE_OPTIONS) {
                        if (hasPerm(sender, "sharedhealth.toggle." + opt) || hasPerm(sender, "sharedhealth.toggle.*")) {
                            completions.add(opt);
                        }
                    }
                    return filterPrefix(completions, args[1]);
                }
                case "set" -> {
                    for (String opt : SET_OPTIONS) {
                        if (hasPerm(sender, "sharedhealth.set." + opt) || hasPerm(sender, "sharedhealth.set.*")) {
                            completions.add(opt);
                        }
                    }
                    return filterPrefix(completions, args[1]);
                }
                default -> {
                    return Collections.emptyList();
                }
            }
        }

        return Collections.emptyList();
    }

    private boolean isKnownToggleOption(String option) {
        for (String opt : TOGGLE_OPTIONS) {
            if (opt.equals(option)) return true;
        }
        return false;
    }

    private boolean hasAnyTogglePerm(CommandSender sender) {
        if (hasPerm(sender, "sharedhealth.toggle.*")) return true;
        for (String opt : TOGGLE_OPTIONS) {
            if (hasPerm(sender, "sharedhealth.toggle." + opt)) return true;
        }
        return false;
    }

    private boolean hasAnySetPerm(CommandSender sender) {
        if (hasPerm(sender, "sharedhealth.set.*")) return true;
        for (String opt : SET_OPTIONS) {
            if (hasPerm(sender, "sharedhealth.set." + opt)) return true;
        }
        return false;
    }

    private List<String> filterPrefix(List<String> list, String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<>();
        for (String s : list) {
            if (s.toLowerCase(Locale.ROOT).startsWith(lower)) {
                result.add(s);
            }
        }
        return result;
    }

    private boolean hasPerm(CommandSender sender, String permNode) {
        return sender.hasPermission(permNode) || sender.hasPermission("sharedhealth.*");
    }
}
