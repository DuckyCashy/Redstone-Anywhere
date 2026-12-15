package xyz.duckycash.redstoneanywhere.items;

import org.bukkit.inventory.ItemStack;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;

public final class StickyRepeater {
    private StickyRepeater() {}
    public static ItemStack create(RedStoneAnywhere plugin) {
        return new RedstoneItem(plugin).create("repeater");
    }
}
