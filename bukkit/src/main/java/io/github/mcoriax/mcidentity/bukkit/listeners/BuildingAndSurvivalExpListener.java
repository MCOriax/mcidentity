package io.github.mcoriax.mcidentity.bukkit.listeners;

import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.bukkit.util.BlockFlag;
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
 * <p>The {@code place_block} handler marks every player-placed block with a
 * metadata flag. A location that already carries the flag is never rewarded
 * again, which prevents the classic place / break / replace EXP farm at a fixed
 * spot while still rewarding genuine building.</p>
 */
public class BuildingAndSurvivalExpListener implements Listener {

    /** Metadata key used to flag blocks that were already rewarded once. */
    private static final String PLACED_METADATA_KEY = "mcidentity_placed";

    private final MCIdentityLifecycle lifecycle;
    private final ExperienceManager exp;

    /**
     * Creates the listener.
     * @param lifecycle The services of the running plugin.
     */
    public BuildingAndSurvivalExpListener(MCIdentityLifecycle lifecycle) {
        this.lifecycle = lifecycle;
        this.exp = lifecycle.experience();
    }

    /**
     * Awards EXP when a player places a block for the first time at a given location.
     * @param event The block place event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlockPlaced();

        // Anti-exploit: skip blocks placed where we have already rewarded a placement.
        if (BlockFlag.isSet(block, lifecycle.plugin(), PLACED_METADATA_KEY)) {
            return;
        }
        BlockFlag.set(block, lifecycle.plugin(), PLACED_METADATA_KEY);

        exp.awardExp(player, ExpAction.PLACE_BLOCK, block.getType().name().toLowerCase());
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
