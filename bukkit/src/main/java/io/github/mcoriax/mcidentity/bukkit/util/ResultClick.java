package io.github.mcoriax.mcidentity.bukkit.util;

import org.bukkit.Material;
import org.bukkit.entity.HumanEntity;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;

/**
 * Tells whether a click on a result slot really takes the item out.
 *
 * <p>The server reports a shift click also when the inventory is full. Then
 * nothing moves and nothing is used up, so it must not give EXP.</p>
 */
public final class ResultClick {

    private ResultClick() {
    }

    /**
     * Checks a click on a slot that holds a result.
     * @param event The click.
     * @return True when the clicked item leaves the slot.
     */
    public static boolean takesItem(InventoryClickEvent event) {
        ItemStack item = event.getCurrentItem();
        if (isEmpty(item)) {
            return false;
        }
        HumanEntity player = event.getWhoClicked();
        return takesItem(event.getAction(),
            hasRoom(player.getInventory().getStorageContents(), item),
            isEmpty(event.getClick() == ClickType.SWAP_OFFHAND
                ? player.getInventory().getItemInOffHand()
                : event.getHotbarButton() >= 0 ? player.getInventory().getItem(event.getHotbarButton()) : null));
    }

    static boolean takesItem(InventoryAction action, boolean hasRoom, boolean swapSlotEmpty) {
        return switch (action) {
            case PICKUP_ALL, PICKUP_HALF, PICKUP_SOME, PICKUP_ONE, SWAP_WITH_CURSOR, DROP_ALL_SLOT, DROP_ONE_SLOT -> true;
            case MOVE_TO_OTHER_INVENTORY -> hasRoom;
            case HOTBAR_SWAP -> swapSlotEmpty;
            default -> false;
        };
    }

    static boolean hasRoom(ItemStack[] storage, ItemStack item) {
        return Arrays.stream(storage).anyMatch(slot -> isEmpty(slot)
            || slot.isSimilar(item) && slot.getAmount() < slot.getMaxStackSize());
    }

    private static boolean isEmpty(ItemStack item) {
        return item == null || item.getType() == Material.AIR;
    }
}
