package xyz.duckycash.redstoneanywhere;
import org.bukkit.plugin.java.JavaPlugin;
import xyz.duckycash.redstoneanywhere.commands.CommandTabCompleter;
import xyz.duckycash.redstoneanywhere.commands.RedstoneCommand;
import xyz.duckycash.redstoneanywhere.config.ConfigManager;
import xyz.duckycash.redstoneanywhere.items.ItemMenuListener;
import xyz.duckycash.redstoneanywhere.items.RecipeManager;
import xyz.duckycash.redstoneanywhere.listeners.BlockBreakListener;
import xyz.duckycash.redstoneanywhere.listeners.BlockPlaceListener;
import xyz.duckycash.redstoneanywhere.listeners.ExplosionListener;
import xyz.duckycash.redstoneanywhere.listeners.RedstoneListener;
import xyz.duckycash.redstoneanywhere.listeners.PlayerInteractListener;
import xyz.duckycash.redstoneanywhere.listeners.PistonListener;
import xyz.duckycash.redstoneanywhere.persistence.PlacementStorage;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;
import xyz.duckycash.redstoneanywhere.redstone.RedstoneManager;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
public final class RedStoneAnywhere extends JavaPlugin {
 private ConfigManager configManager; private PlacementStorage placementStorage; private PlacementManager placementManager; private RedstoneManager redstoneManager;
 @Override public void onEnable() {
  saveDefaultConfig(); saveResource("messages.yml", false); saveResource("recipes.yml", false);
  configManager = new ConfigManager(this); placementStorage = new PlacementStorage(this);
  placementManager = new PlacementManager(this, placementStorage); redstoneManager = new RedstoneManager(this, placementManager); placementStorage.load();
  PlayerInteractListener interact = new PlayerInteractListener(this, placementManager);
  ItemMenuListener itemMenu = new ItemMenuListener(this);
  getServer().getPluginManager().registerEvents(interact, this); getServer().getPluginManager().registerEvents(itemMenu, this);
  getServer().getPluginManager().registerEvents(new BlockBreakListener(this, placementManager), this);
  getServer().getPluginManager().registerEvents(new BlockPlaceListener(this, placementManager), this);
  getServer().getPluginManager().registerEvents(new ExplosionListener(this, placementManager), this);
  getServer().getPluginManager().registerEvents(new PistonListener(this, placementManager), this);
  getServer().getPluginManager().registerEvents(new RedstoneListener(this), this); interact.restoreDisplays();
  RedstoneCommand command = new RedstoneCommand(this, configManager, placementManager, itemMenu);
  var rsaCommand = getCommand("rsa");
  if (rsaCommand == null) throw new IllegalStateException("Command 'rsa' is missing from plugin.yml; refusing to enable without its command.");
  rsaCommand.setExecutor(command);
  rsaCommand.setTabCompleter(new CommandTabCompleter());
  new RecipeManager(this).register(); exportResourcePack(); redstoneManager.start();
  getLogger().info("Registered /rsa (alias: /redstoneanywhere).");
  getLogger().info("RedStone Anywhere enabled with " + placementManager.getAll().size() + " saved placements.");
 }
 private void exportResourcePack() {
  File pack = new File(getDataFolder(), "RedStoneAnywhere-Resource-Pack.zip");
  try (var input = getResource("RedStoneAnywhere-Resource-Pack.zip")) {
   if (input == null) { getLogger().warning("Bundled resource pack is missing."); return; }
   if (!getDataFolder().exists() && !getDataFolder().mkdirs()) throw new java.io.IOException("Could not create plugin data directory.");
   Files.copy(input, pack.toPath(), StandardCopyOption.REPLACE_EXISTING); getLogger().info("Resource pack exported (updated) at " + pack.getAbsolutePath());
  } catch (java.io.IOException exception) { getLogger().severe("Could not export resource pack: " + exception.getMessage()); }
 }
 @Override public void onDisable() { if (redstoneManager != null) redstoneManager.stop(); if (placementStorage != null) placementStorage.save(); }
 public void reloadPluginConfiguration() { reloadConfig(); configManager.reload(); }
 public ConfigManager getConfigManager() { return configManager; }
 public PlacementManager getPlacementManager() { return placementManager; }
 public RedstoneManager getRedstoneManager() { return redstoneManager; }
}
