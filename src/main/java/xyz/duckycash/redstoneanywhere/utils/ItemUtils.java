package xyz.duckycash.redstoneanywhere.utils;

import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;

public final class ItemUtils {
    private ItemUtils() {}

    public static String getStringTag(ItemStack item, NamespacedKey key) {
        if (item == null || !item.hasItemMeta()) return null;
        return item.getItemMeta().getPersistentDataContainer().get(key, PersistentDataType.STRING);
    }

    public static NamespacedKey key(Plugin plugin, String value) {
        return new NamespacedKey(plugin, value);
    }
}
