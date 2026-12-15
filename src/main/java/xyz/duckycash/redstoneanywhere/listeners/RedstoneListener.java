package xyz.duckycash.redstoneanywhere.listeners;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockRedstoneEvent;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;
public final class RedstoneListener implements Listener {
 private final RedStoneAnywhere plugin;
 public RedstoneListener(RedStoneAnywhere plugin) { this.plugin = plugin; }
 @EventHandler public void onRedstoneChange(BlockRedstoneEvent event) {
  if (plugin.getConfig().getBoolean("redstone.vanilla-output-bridge", true)) {
   int custom = plugin.getRedstoneManager().customPowerAt(event.getBlock().getLocation());
   if (custom > event.getNewCurrent()) event.setNewCurrent(custom);
  }
  if (event.getOldCurrent() != event.getNewCurrent()) {
   var block = event.getBlock();
   plugin.getRedstoneManager().refreshSoon(block.getWorld(), block.getX(), block.getY(), block.getZ());
  }
 }
}
