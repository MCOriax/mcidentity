package io.github.mcoriax.mcidentity.bukkit.listeners;

import io.github.mcoriax.mcidentity.bukkit.util.BlockMark;
import io.github.mcoriax.mcidentity.bukkit.util.ExpAction;
import io.github.mcoriax.mcidentity.bukkit.util.ExperienceManager;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerFishEvent;

/**
 * Handles gathering related EXP actions:
 * {@code break_ore}, {@code chop_tree}, {@code harvest_crop} and {@code fish_caught}.
 */
public class GatheringExpListener implements Listener {

    private final ExperienceManager exp;

    /**
     * Creates the listener.
     * @param exp Awards the EXP.
     */
    public GatheringExpListener(ExperienceManager exp) {
        this.exp = exp;
    }

    /**
     * Awards EXP for breaking ores, chopping logs and harvesting mature crops. Ores and logs that a
     * player placed give none.
     * @param event The block break event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlock();
        Material type = block.getType();
        String typeName = type.name().toLowerCase();

        // Every break takes the marks off, also when the player's profession pays nothing.
        boolean placed = BlockMark.PLACED.takeOff(block);
        if (PlacedBlockListener.isOre(type)) {
            if (!placed) {
                exp.awardExp(player, ExpAction.BREAK_ORE, typeName);
            }
        } else if (Tag.LOGS.isTagged(type)) {
            if (!placed) {
                exp.awardExp(player, ExpAction.CHOP_TREE, typeName);
            }
        } else if (isMatureCrop(block)) {
            BlockMark.PLANTED.takeOff(block);
            exp.awardExp(player, ExpAction.HARVEST_CROP, typeName);
        }
    }

    /**
     * Awards EXP when a player successfully reels in a fish.
     * @param event The player fish event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerFish(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) {
            return;
        }

        exp.awardExp(event.getPlayer(), ExpAction.FISH_CAUGHT);
    }

    /**
     * Determines whether a block is a fully grown crop.
     * @param block The block.
     * @return true if the block is a crop at its maximum age.
     */
    private boolean isMatureCrop(Block block) {
        if (block.getBlockData() instanceof Ageable ageable) {
            return ageable.getAge() == ageable.getMaximumAge();
        }
        return false;
    }
}
