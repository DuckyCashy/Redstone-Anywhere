package xyz.duckycash.redstoneanywhere.listeners;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;
import xyz.duckycash.redstoneanywhere.items.RedstoneItem;
import xyz.duckycash.redstoneanywhere.placement.PlacementData;
import xyz.duckycash.redstoneanywhere.placement.PlacementManager;
import java.util.List;
public final class BlockBreakListener implements Listener {
 private final RedStoneAnywhere plugin;
 private final PlacementManager placements;
 private final RedstoneItem items;
 private final NamespacedKey supportKey;
 public BlockBreakListener(RedStoneAnywhere plugin, PlacementManager placements) {
  this.plugin = plugin; this.placements = placements; this.items = new RedstoneItem(plugin);
  this.supportKey = new NamespacedKey(plugin, "support");
 }
 @EventHandler(ignoreCancelled = true) public void onBlockBreak(BlockBreakEvent event) {
  Block block = event.getBlock();
  List<PlacementData> attached = placements.getAll().stream()
   .filter(p -> p.worldId().equals(block.getWorld().getUID()) && p.x() == block.getX()
    && p.y() == block.getY() && p.z() == block.getZ()).toList();
  if (attached.isEmpty()) return;
  Location drop = block.getLocation().add(0.5, 0.5, 0.5);
  for (PlacementData p : attached) {
   ItemStack item = items.create(p.component());
   block.getWorld().dropItemNaturally(drop, item);
   placements.removeAt(block.getLocation(), p.blockFace());
  }
  String prefix = block.getX() + ":" + block.getY() + ":" + block.getZ() + ":";
  for (ItemDisplay display : block.getWorld().getEntitiesByClass(ItemDisplay.class)) {
   String key = display.getPersistentDataContainer().get(supportKey, PersistentDataType.STRING);
   if (key != null && key.startsWith(prefix)) display.remove();
  }
  plugin.getRedstoneManager().refreshSoon(block.getWorld(), block.getX(), block.getY(), block.getZ());
 }
}
