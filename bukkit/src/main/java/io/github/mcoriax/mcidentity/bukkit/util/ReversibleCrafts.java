package io.github.mcoriax.mcidentity.bukkit.util;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.ShapelessRecipe;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Finds crafts that can be undone, such as a block from ingots. They give no
 * EXP, because the same items could be crafted back and forth.
 */
public final class ReversibleCrafts {

    private record Craft(Material ingredient, Material result) {
    }

    private final Map<Craft, Boolean> known = new ConcurrentHashMap<>();

    /**
     * Checks a craft.
     * @param matrix The items in the crafting grid.
     * @param result The crafted item.
     * @return True when one of the items can be crafted from the result.
     */
    public boolean isReversible(ItemStack[] matrix, ItemStack result) {
        for (ItemStack item : matrix) {
            if (item != null && item.getType() != Material.AIR && known.computeIfAbsent(
                    new Craft(item.getType(), result.getType()),
                    craft -> isMadeFrom(Bukkit.getRecipesFor(new ItemStack(craft.ingredient())), new ItemStack(craft.result())))) {
                return true;
            }
        }
        return false;
    }

    static boolean isMadeFrom(List<Recipe> recipes, ItemStack item) {
        return recipes.stream().flatMap(recipe -> ingredients(recipe).stream())
            .filter(Objects::nonNull).anyMatch(choice -> choice.test(item));
    }

    private static Collection<RecipeChoice> ingredients(Recipe recipe) {
        return switch (recipe) {
            case ShapedRecipe shaped -> shaped.getChoiceMap().values();
            case ShapelessRecipe shapeless -> shapeless.getChoiceList();
            default -> List.of();
        };
    }
}
