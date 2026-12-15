package xyz.duckycash.redstoneanywhere.config;

import org.bukkit.ChatColor;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;

import java.io.File;

public final class ConfigManager {
    private final RedStoneAnywhere plugin;
    private FileConfiguration messages;

    public ConfigManager(RedStoneAnywhere plugin) {
        this.plugin = plugin;
        reload();
    }

    public void reload() {
        File file = new File(plugin.getDataFolder(), "messages.yml");
        this.messages = YamlConfiguration.loadConfiguration(file);
    }

    public String message(String path) {
        String prefix = messages.getString("prefix", "");
        String value = messages.getString(path, "&cMissing message: " + path);
        return color(prefix + value);
    }

    public String color(String value) {
        return ChatColor.translateAlternateColorCodes('&', value);
    }
}
