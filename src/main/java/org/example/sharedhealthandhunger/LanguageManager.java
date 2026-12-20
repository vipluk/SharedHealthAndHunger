package org.example.sharedhealthandhunger;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Odpowiada za wielojęzyczność pluginu (English / Deutsch / Polski),
 * w tym język osobisty per-gracz (user_data.yml) oraz język globalny (config.yml).
 * Wykorzystuje wyłącznie nowoczesne Paper Adventure API (jeden przebieg legacyAmpersand).
 */
public class LanguageManager {

    private static final LegacyComponentSerializer AMPERSAND = LegacyComponentSerializer.legacyAmpersand();

    private final Main plugin;
    private final Map<String, FileConfiguration> langConfigs = new ConcurrentHashMap<>();
    private final Map<String, FileConfiguration> defaultLangConfigs = new ConcurrentHashMap<>();
    private final Map<UUID, String> playerLanguages = new ConcurrentHashMap<>();
    private String globalLanguage = "en";
    private File userDataFile;

    public LanguageManager(Main plugin) {
        this.plugin = plugin;
    }

    public void init() {
        saveLanguageFiles();
        loadLanguage();
        loadUserData();
    }

    public void saveLanguageFiles() {
        if (!plugin.getDataFolder().exists() && !plugin.getDataFolder().mkdirs()) {
            plugin.getLogger().warning("Could not create plugin data folder!");
        }
        String[] files = {"messages_en.yml", "messages_de.yml", "messages_pl.yml"};
        for (String name : files) {
            File target = new File(plugin.getDataFolder(), name);
            if (!target.exists()) {
                plugin.saveResource(name, false);
            }
        }
    }

    public void loadLanguage() {
        String cfgLang = plugin.getConfig().getString("language", "en");
        if (cfgLang == null || !isSupportedLanguage(cfgLang)) {
            if (cfgLang != null && !cfgLang.isEmpty()) {
                plugin.getLogger().warning("Language '" + cfgLang + "' is not supported (available: en, de, pl). Falling back to English.");
            }
            globalLanguage = "en";
        } else {
            globalLanguage = cfgLang.toLowerCase();
        }

        langConfigs.clear();
        defaultLangConfigs.clear();
        for (String code : new String[]{"en", "de", "pl"}) {
            String resourceName = "messages_" + code + ".yml";
            FileConfiguration bundled = loadBundledConfig(resourceName);
            if (bundled != null) {
                defaultLangConfigs.put(code, bundled);
            }
            File langFile = new File(plugin.getDataFolder(), resourceName);
            if (langFile.exists()) {
                FileConfiguration fileCfg = YamlConfiguration.loadConfiguration(langFile);
                if (bundled != null) {
                    boolean changed = false;
                    for (String key : bundled.getKeys(false)) {
                        if (!fileCfg.contains(key)) {
                            fileCfg.set(key, bundled.get(key));
                            changed = true;
                        }
                    }
                    if (changed) {
                        try {
                            fileCfg.save(langFile);
                        } catch (IOException e) {
                            plugin.getLogger().warning("Failed to update " + resourceName + " with new keys: " + e.getMessage());
                        }
                    }
                }
                langConfigs.put(code, fileCfg);
            } else if (bundled != null) {
                langConfigs.put(code, bundled);
            }
        }
    }

    private FileConfiguration loadBundledConfig(String resourceName) {
        try (InputStream is = plugin.getResource(resourceName)) {
            if (is == null) return null;
            return YamlConfiguration.loadConfiguration(new InputStreamReader(is, StandardCharsets.UTF_8));
        } catch (IOException e) {
            plugin.getLogger().warning("Failed to read bundled resource " + resourceName + ": " + e.getMessage());
            return null;
        }
    }

    public void loadUserData() {
        playerLanguages.clear();
        userDataFile = new File(plugin.getDataFolder(), "user_data.yml");
        if (!userDataFile.exists()) {
            return;
        }
        FileConfiguration userData = YamlConfiguration.loadConfiguration(userDataFile);
        ConfigurationSection section = userData.getConfigurationSection("player-languages");
        if (section == null) {
            return;
        }
        for (String uuidStr : section.getKeys(false)) {
            String lang = section.getString(uuidStr);
            if (lang != null && isSupportedLanguage(lang)) {
                try {
                    playerLanguages.put(UUID.fromString(uuidStr), lang.toLowerCase());
                } catch (IllegalArgumentException ignored) {
                    plugin.getLogger().warning("Invalid UUID in user_data.yml: " + uuidStr);
                }
            }
        }
    }

    public void saveUserData() {
        if (userDataFile == null) {
            userDataFile = new File(plugin.getDataFolder(), "user_data.yml");
        }
        FileConfiguration userData = new YamlConfiguration();
        for (Map.Entry<UUID, String> entry : playerLanguages.entrySet()) {
            userData.set("player-languages." + entry.getKey().toString(), entry.getValue());
        }
        try {
            userData.save(userDataFile);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save user_data.yml: " + e.getMessage());
        }
    }

    public boolean isSupportedLanguage(String lang) {
        if (lang == null) return false;
        String lower = lang.toLowerCase();
        return lower.equals("en") || lower.equals("de") || lower.equals("pl");
    }

    public String getNextLanguage(String current) {
        if (current == null) return "de";
        return switch (current.toLowerCase()) {
            case "en" -> "de";
            case "de" -> "pl";
            default -> "en";
        };
    }

    public String getSenderLang(CommandSender sender) {
        if (sender instanceof Player player) {
            String pref = playerLanguages.get(player.getUniqueId());
            if (isSupportedLanguage(pref)) {
                return pref.toLowerCase();
            }
        }
        return isSupportedLanguage(globalLanguage) ? globalLanguage : "en";
    }

    public String getPlayerLang(OfflinePlayer player) {
        if (player != null) {
            String pref = playerLanguages.get(player.getUniqueId());
            if (isSupportedLanguage(pref)) {
                return pref.toLowerCase();
            }
        }
        return isSupportedLanguage(globalLanguage) ? globalLanguage : "en";
    }

    public String getCurrentLanguage() {
        return globalLanguage;
    }

    public void setGlobalLanguage(String lang) {
        if (!isSupportedLanguage(lang)) return;
        globalLanguage = lang.toLowerCase();
        plugin.getConfig().set("language", globalLanguage);
        plugin.saveConfig();
        loadLanguage();
    }

    public void setPlayerLanguage(UUID uuid, String lang) {
        if (uuid == null || !isSupportedLanguage(lang)) return;
        playerLanguages.put(uuid, lang.toLowerCase());
        saveUserData();
    }

    public String getRawTemplate(String lang, String key) {
        String safeLang = isSupportedLanguage(lang) ? lang.toLowerCase() : "en";
        FileConfiguration cfg = langConfigs.get(safeLang);
        if (cfg != null && cfg.contains(key)) {
            return cfg.getString(key, key);
        }
        FileConfiguration bundledSame = defaultLangConfigs.get(safeLang);
        if (bundledSame != null && bundledSame.contains(key)) {
            return bundledSame.getString(key, key);
        }
        FileConfiguration fallback = langConfigs.get("en");
        if (fallback != null && fallback.contains(key)) {
            return fallback.getString(key, key);
        }
        FileConfiguration bundledEn = defaultLangConfigs.get("en");
        if (bundledEn != null && bundledEn.contains(key)) {
            return bundledEn.getString(key, key);
        }
        return key;
    }

    private String applyPlaceholders(String template, Map<String, String> placeholders) {
        if (placeholders == null || placeholders.isEmpty()) {
            return template;
        }
        String result = template;
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            result = result.replace(entry.getKey(), entry.getValue());
        }
        return result;
    }

    public Component deserialize(String ampersandText) {
        return AMPERSAND.deserialize(ampersandText);
    }

    public Component getComponent(CommandSender sender, String key) {
        return getComponentFormatted(sender, key, Collections.emptyMap());
    }

    public Component getComponentFormatted(CommandSender sender, String key, Map<String, String> placeholders) {
        String lang = getSenderLang(sender);
        String prefix = getRawTemplate(lang, "prefix");
        String body = applyPlaceholders(getRawTemplate(lang, key), placeholders);
        return AMPERSAND.deserialize(prefix + body);
    }

    public Component getRawComponent(CommandSender sender, String key) {
        return getRawComponentFormatted(sender, key, Collections.emptyMap());
    }

    public Component getRawComponentFormatted(CommandSender sender, String key, Map<String, String> placeholders) {
        String lang = getSenderLang(sender);
        String body = applyPlaceholders(getRawTemplate(lang, key), placeholders);
        return AMPERSAND.deserialize(body);
    }

    public void sendMessage(CommandSender sender, String key) {
        sender.sendMessage(getComponent(sender, key));
    }

    public void sendFormatted(CommandSender sender, String key, Map<String, String> placeholders) {
        sender.sendMessage(getComponentFormatted(sender, key, placeholders));
    }

    public void broadcast(String key) {
        broadcastFormatted(key, Collections.emptyMap());
    }

    public void broadcastFormatted(String key, String target, String replacement) {
        broadcastFormatted(key, Map.of(target, replacement));
    }

    public void broadcastFormatted(String key, Map<String, String> placeholders) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendMessage(getComponentFormatted(player, key, placeholders));
        }
        Bukkit.getConsoleSender().sendMessage(getComponentFormatted(Bukkit.getConsoleSender(), key, placeholders));
    }

    public void clearCache() {
        playerLanguages.clear();
        langConfigs.clear();
        defaultLangConfigs.clear();
    }
}
