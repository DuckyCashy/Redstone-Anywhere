package xyz.duckycash.redstoneanywhere.items;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;

import java.util.List;

public final class RedstoneItem {
    private final RedStoneAnywhere plugin;
    private final NamespacedKey componentKey;

    public RedstoneItem(RedStoneAnywhere plugin) {
        this.plugin = plugin;
        this.componentKey = new NamespacedKey(plugin, "component");
    }

    public ItemStack create(String component) {
        Material material = switch (component.toLowerCase()) {
            case "dust" -> Material.REDSTONE;
            case "torch" -> Material.REDSTONE_TORCH;
            case "repeater" -> Material.REPEATER;
            case "comparator" -> Material.COMPARATOR;
            default -> throw new IllegalArgumentException("Unknown component: " + component);
        };

        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;
        meta.setDisplayName(switch (component.toLowerCase()) {
            case "dust" -> "§cSticky Redstone Dust";
            case "torch" -> "§cSticky Redstone Torch";
            case "repeater" -> "§cSticky Repeater";
            case "comparator" -> "§cSticky Comparator";
            default -> component;
        });
        meta.setLore(List.of("§7RedStone Anywhere component", "§8Component: " + component.toLowerCase()));
        meta.getPersistentDataContainer().set(componentKey, PersistentDataType.STRING, component.toLowerCase());
        item.setItemMeta(meta);
        return item;
    }

    public String getComponent(ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(componentKey, PersistentDataType.STRING);
    }
}
