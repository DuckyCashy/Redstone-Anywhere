package xyz.duckycash.redstoneanywhere.items;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ShapedRecipe;
import xyz.duckycash.redstoneanywhere.RedStoneAnywhere;

public final class RecipeManager {
    private final RedStoneAnywhere plugin;
    private final RedstoneItem items;

    public RecipeManager(RedStoneAnywhere plugin) {
        this.plugin = plugin;
        this.items = new RedstoneItem(plugin);
    }

    public void register() {
        if (!plugin.getConfig().getBoolean("settings.recipes", true)) return;
        addThreeRows("sticky_dust", " R ", "RSR", " R ", 'R', Material.REDSTONE, 'S', Material.SLIME_BALL, "dust");
        addTwoRows("sticky_torch", "S", "T", 'S', Material.SLIME_BALL, 'T', Material.REDSTONE_TORCH, "torch");
        addTwoRows("sticky_repeater", "S", "R", 'S', Material.SLIME_BALL, 'R', Material.REPEATER, "repeater");
        addTwoRows("sticky_comparator", "S", "C", 'S', Material.SLIME_BALL, 'C', Material.COMPARATOR, "comparator");
    }

    private void addTwoRows(String key, String firstRow, String secondRow, char first,
                            Material firstMaterial, char second, Material secondMaterial, String component) {
        ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(plugin, key), items.create(component));
        recipe.shape(firstRow, secondRow);
        recipe.setIngredient(first, firstMaterial);
        recipe.setIngredient(second, secondMaterial);
        Bukkit.addRecipe(recipe);
    }

    private void addThreeRows(String key, String row1, String row2, String row3, char first,
                              Material firstMaterial, char second, Material secondMaterial, String component) {
        ShapedRecipe recipe = new ShapedRecipe(new NamespacedKey(plugin, key), items.create(component));
        recipe.shape(row1, row2, row3);
        recipe.setIngredient(first, firstMaterial);
        recipe.setIngredient(second, secondMaterial);
        Bukkit.addRecipe(recipe);
    }
}
