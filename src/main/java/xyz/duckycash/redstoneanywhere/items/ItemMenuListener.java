package xyz.duckycash.redstoneanywhere.items;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;
import java.util.List;
public final class ItemMenuListener implements Listener {
 private final RedstoneItem items;
 public ItemMenuListener(RedStoneAnywhere plugin) { items = new RedstoneItem(plugin); }
 public void open(Player player) {
  Inventory inv = Bukkit.createInventory(new MenuHolder(), 27, "RedStone Anywhere");
  inv.setItem(10, items.create("dust")); inv.setItem(12, items.create("torch"));
  inv.setItem(14, items.create("repeater")); inv.setItem(16, items.create("comparator"));
  ItemStack info = new ItemStack(Material.BOOK); ItemMeta meta = info.getItemMeta();
  if (meta != null) { meta.setDisplayName("§eCustom Components"); meta.setLore(List.of("§7Click a component to receive it.", "§8Vanilla redstone items remain unchanged.")); info.setItemMeta(meta); }
  inv.setItem(22, info); player.openInventory(inv);
 }
 @EventHandler public void onClick(InventoryClickEvent event) {
  if (!(event.getView().getTopInventory().getHolder() instanceof MenuHolder)) return;
  event.setCancelled(true);
  if (!(event.getWhoClicked() instanceof Player player) || event.getClickedInventory() != event.getView().getTopInventory()) return;
  String component = items.getComponent(event.getCurrentItem()); if (component == null) return;
  ItemStack reward = items.create(component);
  player.getInventory().addItem(reward).values().forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
  player.sendMessage("§aReceived " + reward.getItemMeta().getDisplayName() + "§a.");
 }
 @EventHandler public void onDrag(InventoryDragEvent event) {
  if (event.getView().getTopInventory().getHolder() instanceof MenuHolder) event.setCancelled(true);
 }
 private static final class MenuHolder implements InventoryHolder { @Override public Inventory getInventory() { return null; } }
}
