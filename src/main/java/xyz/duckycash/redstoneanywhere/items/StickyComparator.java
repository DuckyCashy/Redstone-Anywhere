package xyz.duckycash.redstoneanywhere.items;

import org.bukkit.inventory.ItemStack;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;

public final class StickyComparator {
    private StickyComparator() {}
    public static ItemStack create(RedStoneAnywhere plugin) {
        return new RedstoneItem(plugin).create("comparator");
    }
}
