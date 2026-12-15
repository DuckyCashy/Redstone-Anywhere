package xyz.duckycash.redstoneanywhere;

import org.bukkit.plugin.java.JavaPlugin;
import xyz.duckycash.redstoneanywhere.commands.RedstoneCommand;
import xyz.duckycash.redstoneanywhere.commands.CommandTabCompleter;
import xyz.duckycash.redstoneanywhere.config.ConfigManager;
import xyz.duckycash.redstoneanywhere.listeners.BlockBreakListener;
import xyz.duckycash.redstoneanywhere.listeners.PlayerInteractListener;
import xyz.duckycash.redstoneanywhere.persistence.PlacementStorage;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;

public final class RedStoneAnywhere extends JavaPlugin {

    private ConfigManager configManager;
    private PlacementStorage placementStorage;
    private PlacementManager placementManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("messages.yml", false);
        saveResource("recipes.yml", false);

        this.configManager = new ConfigManager(this);
        this.placementStorage = new PlacementStorage(this);
        this.placementManager = new PlacementManager(this, placementStorage);

        getServer().getPluginManager().registerEvents(
            new PlayerInteractListener(this, placementManager), this
        );
        getServer().getPluginManager().registerEvents(
            new BlockBreakListener(placementManager), this
        );

        RedstoneCommand command = new RedstoneCommand(this, configManager, placementManager);
        if (getCommand("redstoneanywhere") != null) {
            getCommand("redstoneanywhere").setExecutor(command);
            getCommand("redstoneanywhere").setTabCompleter(new CommandTabCompleter());
        }

        placementStorage.load();
        getLogger().info("RedStone Anywhere enabled.");
    }

    @Override
    public void onDisable() {
        if (placementStorage != null) {
            placementStorage.save();
        }
    }

    public void reloadPluginConfiguration() {
        reloadConfig();
        configManager.reload();
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public PlacementManager getPlacementManager() {
        return placementManager;
    }
}
