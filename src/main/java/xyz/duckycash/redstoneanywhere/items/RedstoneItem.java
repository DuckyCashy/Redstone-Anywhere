package xyz.duckycash.redstoneanywhere.items;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;
import java.util.List;
import java.util.Locale;
public final class RedstoneItem {
 private final NamespacedKey componentKey;
 public RedstoneItem(RedStoneAnywhere plugin) { componentKey = new NamespacedKey(plugin, "component"); }
 public ItemStack create(String component) {
  String id = component.toLowerCase(Locale.ROOT);
  String model = switch (id) { case "dust" -> "sticky_redstone_dust"; case "torch" -> "sticky_redstone_torch"; case "repeater" -> "sticky_repeater"; case "comparator" -> "sticky_comparator"; default -> throw new IllegalArgumentException("Unknown component: " + component); };
  String name = switch (id) { case "dust" -> "Sticky Redstone Dust"; case "torch" -> "Sticky Redstone Torch"; case "repeater" -> "Sticky Repeater"; default -> "Sticky Comparator"; };
  ItemStack item = new ItemStack(Material.PAPER);
  ItemMeta meta = item.getItemMeta();
  if (meta == null) return item;
  meta.setDisplayName("§c" + name);
  meta.setLore(List.of("§7RedStone Anywhere", "§8A separate, face-mounted redstone component"));
  meta.setItemModel(new NamespacedKey("redstoneanywhere", model));
  meta.getPersistentDataContainer().set(componentKey, PersistentDataType.STRING, id);
  item.setItemMeta(meta);
  return item;
 }
 public String getComponent(ItemStack item) {
  if (item == null || item.getType() != Material.PAPER || !item.hasItemMeta()) return null;
  String id = item.getItemMeta().getPersistentDataContainer().get(componentKey, PersistentDataType.STRING);
  return id != null && List.of("dust","torch","repeater","comparator").contains(id) ? id : null;
 }
}
