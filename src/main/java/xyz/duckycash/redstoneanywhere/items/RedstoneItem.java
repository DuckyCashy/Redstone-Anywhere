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

    public RedstoneItem(RedStoneAnywhere plugin) {
        this.componentKey = new NamespacedKey(plugin, "component");
    }

    public ItemStack create(String component) {
        String id = component.toLowerCase(Locale.ROOT);
        Material material = switch (id) {
            case "dust" -> Material.REDSTONE;
            case "torch" -> Material.REDSTONE_TORCH;
            case "repeater" -> Material.REPEATER;
            case "comparator" -> Material.COMPARATOR;
            default -> throw new IllegalArgumentException("Unknown component: " + component);
        };
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;
        String model = switch (id) {
            case "dust" -> "sticky_redstone_dust";
            case "torch" -> "sticky_redstone_torch";
            case "repeater" -> "sticky_repeater";
            default -> "sticky_comparator";
        };
        meta.setDisplayName("§c" + switch (id) {
            case "dust" -> "Sticky Redstone Dust";
            case "torch" -> "Sticky Redstone Torch";
            case "repeater" -> "Sticky Repeater";
            default -> "Sticky Comparator";
        });
        meta.setLore(List.of("§7RedStone Anywhere", "§8Mounted redstone component"));
        meta.setItemModel(new NamespacedKey("redstoneanywhere", model));
        meta.getPersistentDataContainer().set(componentKey, PersistentDataType.STRING, id);
        item.setItemMeta(meta);
        return item;
    }

    public String getComponent(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(componentKey, PersistentDataType.STRING);
    }
}
