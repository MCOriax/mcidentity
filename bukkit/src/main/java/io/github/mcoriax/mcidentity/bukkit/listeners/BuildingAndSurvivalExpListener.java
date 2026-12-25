package io.github.mcoriax.mcidentity.bukkit.listeners;

import io.github.mcoriax.mcidentity.bukkit.util.BlockMark;
import io.github.mcoriax.mcidentity.bukkit.util.ExpAction;
import io.github.mcoriax.mcidentity.bukkit.util.ExperienceManager;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerShearEntityEvent;
import org.bukkit.inventory.ItemStack;

/**
 * Handles building and survival related EXP actions:
 * {@code place_block}, {@code consume_food} and {@code shear_entity}.
 *
 * <p>The {@code place_block} handler marks every place that gave EXP. It is never
 * rewarded again, which prevents the classic place / break / replace EXP farm at a fixed
 * spot while still rewarding genuine building.</p>
 */
public class BuildingAndSurvivalExpListener implements Listener {

    private final ExperienceManager exp;

    /**
     * Creates the listener.
     * @param exp Awards the EXP.
     */
    public BuildingAndSurvivalExpListener(ExperienceManager exp) {
        this.exp = exp;
    }

    /**
     * Awards EXP when a player places a block for the first time at a given location.
     * @param event The block place event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlockPlaced();

        BlockMark.BUILT.payOnce(block, () -> exp.awardExp(player, ExpAction.PLACE_BLOCK, block.getType().name().toLowerCase()));
    }

    /**
     * Awards EXP when a player consumes a food item.
     * @param event The player item consume event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onItemConsume(PlayerItemConsumeEvent event) {
        ItemStack item = event.getItem();
        if (item == null || !item.getType().isEdible()) {
            // Ignore potions, milk buckets and other non-food consumables.
            return;
        }

        exp.awardExp(event.getPlayer(), ExpAction.CONSUME_FOOD, item.getType().name().toLowerCase());
    }

    /**
     * Awards EXP when a player shears an entity.
     * @param event The player shear entity event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onShearEntity(PlayerShearEntityEvent event) {
        exp.awardExp(event.getPlayer(), ExpAction.SHEAR_ENTITY, event.getEntity().getType().name().toLowerCase());
    }
}
