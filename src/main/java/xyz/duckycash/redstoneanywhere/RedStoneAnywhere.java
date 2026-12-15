package xyz.duckycash.redstoneanywhere;

import org.bukkit.plugin.java.JavaPlugin;
import xyz.duckycash.redstoneanywhere.commands.CommandTabCompleter;
import xyz.duckycash.redstoneanywhere.commands.RedstoneCommand;
import xyz.duckycash.redstoneanywhere.config.ConfigManager;
import xyz.duckycash.redstoneanywhere.listeners.BlockBreakListener;
import xyz.duckycash.redstoneanywhere.listeners.BlockPlaceListener;
import xyz.duckycash.redstoneanywhere.listeners.RedstoneListener;
import xyz.duckycash.redstoneanywhere.listeners.PlayerInteractListener;
import xyz.duckycash.redstoneanywhere.persistence.PlacementStorage;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;
import xyz.duckycash.redstoneanywhere.redstone.RedstoneManager;

public final class RedStoneAnywhere extends JavaPlugin {
    private ConfigManager configManager;
    private PlacementStorage placementStorage;
    private PlacementManager placementManager;
    private RedstoneManager redstoneManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        saveResource("messages.yml", false);
        saveResource("recipes.yml", false);

        configManager = new ConfigManager(this);
        placementStorage = new PlacementStorage(this);
        placementManager = new PlacementManager(this, placementStorage);
        redstoneManager = new RedstoneManager(placementManager);

        placementStorage.load();

        PlayerInteractListener interactListener = new PlayerInteractListener(this, placementManager);
        getServer().getPluginManager().registerEvents(interactListener, this);
        getServer().getPluginManager().registerEvents(
            new BlockBreakListener(this, placementManager), this
        );
        getServer().getPluginManager().registerEvents(new BlockPlaceListener(this), this);
        getServer().getPluginManager().registerEvents(new RedstoneListener(this), this);
        interactListener.restoreDisplays();

        RedstoneCommand command = new RedstoneCommand(this, configManager, placementManager);
        if (getCommand("redstoneanywhere") != null) {
            getCommand("redstoneanywhere").setExecutor(command);
            getCommand("redstoneanywhere").setTabCompleter(new CommandTabCompleter());
        }

        getLogger().info("RedStone Anywhere enabled.");
    }

    @Override
    public void onDisable() {
        if (placementStorage != null) placementStorage.save();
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

    public RedstoneManager getRedstoneManager() {
        return redstoneManager;
    }
}
