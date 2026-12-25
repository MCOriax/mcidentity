package io.github.mcoriax.mcidentity.bukkit.listeners;

import io.github.mcoriax.mcidentity.bukkit.util.BlockMark;
import io.github.mcoriax.mcidentity.bukkit.util.ExpAction;
import io.github.mcoriax.mcidentity.bukkit.util.ExperienceManager;
import io.github.mcoriax.mcidentity.bukkit.util.ResultClick;
import io.github.mcoriax.mcidentity.bukkit.util.ReversibleCrafts;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.BrewEvent;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.event.inventory.FurnaceExtractEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;

/**
 * Handles crafting and processing related EXP actions:
 * {@code craft_item}, {@code smelt_furnace} and {@code brew_potion}.
 */
public class CraftingExpListener implements Listener {

    /** Highest result-slot index of a brewing stand inventory. */
    private static final int BREWING_RESULT_SLOT_MAX = 2;

    private final ExperienceManager exp;
    private final ReversibleCrafts reversible = new ReversibleCrafts();

    /**
     * Creates the listener.
     * @param exp Awards the EXP.
     */
    public CraftingExpListener(ExperienceManager exp) {
        this.exp = exp;
    }

    /**
     * Awards EXP when a player crafts an item. A craft that can be undone gives none.
     * @param event The craft item event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCraftItem(CraftItemEvent event) {
        if (!(event.getWhoClicked() instanceof Player player) || event.getRecipe() == null) {
            return;
        }

        ItemStack result = event.getRecipe().getResult();
        if (result == null || result.getType() == Material.AIR) {
            return;
        }

        if (!ResultClick.takesItem(event) || reversible.isReversible(event.getInventory().getMatrix(), result)) {
            return;
        }

        exp.awardExp(player, ExpAction.CRAFT_ITEM, result.getType().name().toLowerCase());
    }

    /**
     * Awards EXP when a player extracts a smelted item from a furnace.
     * @param event The furnace extract event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onFurnaceExtract(FurnaceExtractEvent event) {
        Player player = event.getPlayer();
        if (player == null || event.getItemType() == null) {
            return;
        }

        exp.awardExp(player, ExpAction.SMELT_FURNACE, event.getItemType().name().toLowerCase());
    }

    /**
     * Marks the bottles a brewing stand just brewed.
     * @param event The brew event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBrew(BrewEvent event) {
        for (int slot = 0; slot <= BREWING_RESULT_SLOT_MAX; slot++) {
            if (event.getContents().getItem(slot) != null) {
                BlockMark.brewed(slot).putOn(event.getBlock());
            }
        }
    }

    /**
     * Awards EXP when a player collects a brewed potion from a brewing stand. Every bottle
     * pays once per brewing.
     * @param event The inventory click event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBrewingCollect(InventoryClickEvent event) {
        if (event.getView().getTopInventory().getType() != InventoryType.BREWING) {
            return;
        }
        // Only the three potion result slots of the brewing stand are relevant.
        int rawSlot = event.getRawSlot();
        if (rawSlot < 0 || rawSlot > BREWING_RESULT_SLOT_MAX) {
            return;
        }
        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        Location stand = event.getView().getTopInventory().getLocation();
        if (stand != null && ResultClick.takesItem(event) && BlockMark.brewed(rawSlot).takeOff(stand.getBlock())) {
            exp.awardExp(player, ExpAction.BREW_POTION);
        }
    }
}
