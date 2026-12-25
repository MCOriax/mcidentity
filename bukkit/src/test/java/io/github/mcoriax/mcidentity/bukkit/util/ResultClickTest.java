package io.github.mcoriax.mcidentity.bukkit.util;

import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapelessRecipe;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Which clicks on a result count, and which crafts can be undone. */
class ResultClickTest {

    private static ItemStack stack(Material type, int amount) {
        ItemStack item = mock(ItemStack.class);
        when(item.getType()).thenReturn(type);
        when(item.getAmount()).thenReturn(amount);
        when(item.getMaxStackSize()).thenReturn(64);
        return item;
    }

    @Test
    void onlyAClickThatMovesTheItemCounts() {
        assertTrue(ResultClick.takesItem(InventoryAction.PICKUP_ALL, false, false));
        assertTrue(ResultClick.takesItem(InventoryAction.DROP_ONE_SLOT, false, false));
        assertTrue(ResultClick.takesItem(InventoryAction.MOVE_TO_OTHER_INVENTORY, true, false));
        assertFalse(ResultClick.takesItem(InventoryAction.MOVE_TO_OTHER_INVENTORY, false, true));
        assertTrue(ResultClick.takesItem(InventoryAction.HOTBAR_SWAP, false, true));
        assertFalse(ResultClick.takesItem(InventoryAction.HOTBAR_SWAP, true, false));
        assertFalse(ResultClick.takesItem(InventoryAction.NOTHING, true, true));
        assertFalse(ResultClick.takesItem(InventoryAction.CLONE_STACK, true, true));
    }

    @Test
    void aFullInventoryHasRoomOnlyOnAStackOfTheSameItem() {
        ItemStack result = stack(Material.STICK, 4);
        ItemStack stone = stack(Material.STONE, 1);
        ItemStack sticks = stack(Material.STICK, 63);
        ItemStack fullSticks = stack(Material.STICK, 64);
        when(sticks.isSimilar(result)).thenReturn(true);
        when(fullSticks.isSimilar(result)).thenReturn(true);

        assertTrue(ResultClick.hasRoom(new ItemStack[]{stone, null}, result));
        assertTrue(ResultClick.hasRoom(new ItemStack[]{stone, sticks}, result));
        assertFalse(ResultClick.hasRoom(new ItemStack[]{stone, fullSticks}, result));
    }

    @Test
    void aCraftIsReversibleWhenItsIngredientIsMadeFromTheResult() {
        ItemStack block = stack(Material.IRON_BLOCK, 1);
        ItemStack stick = stack(Material.STICK, 1);
        RecipeChoice fromBlock = mock(RecipeChoice.class);
        when(fromBlock.test(block)).thenReturn(true);
        ShapelessRecipe ingot = mock(ShapelessRecipe.class);
        when(ingot.getChoiceList()).thenReturn(List.of(fromBlock));

        assertTrue(ReversibleCrafts.isMadeFrom(List.of(ingot), block));
        assertFalse(ReversibleCrafts.isMadeFrom(List.of(ingot), stick));
    }
}
