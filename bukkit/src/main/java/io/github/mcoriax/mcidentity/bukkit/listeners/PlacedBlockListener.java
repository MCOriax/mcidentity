package io.github.mcoriax.mcidentity.bukkit.listeners;

import io.github.mcoriax.mcidentity.bukkit.util.BlockMark;
import org.bukkit.Material;
import org.bukkit.Tag;
import org.bukkit.block.Block;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPistonExtendEvent;
import org.bukkit.event.block.BlockPistonRetractEvent;
import org.bukkit.event.block.BlockPlaceEvent;

/**
 * Marks the ores and logs players place, so breaking them gives no EXP.
 * {@link GatheringExpListener} reads the mark.
 */
public class PlacedBlockListener implements Listener {

    /**
     * Marks a placed ore or log, whatever the player's profession.
     * @param event The block place event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        Block block = event.getBlockPlaced();
        if (isOre(block.getType()) || Tag.LOGS.isTagged(block.getType())) {
            BlockMark.PLACED.putOn(block);
        }
    }

    /**
     * Moves the marks of pushed blocks.
     * @param event The piston event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPistonExtend(BlockPistonExtendEvent event) {
        BlockMark.PLACED.move(event.getBlocks(), event.getDirection());
    }

    /**
     * Moves the marks of pulled blocks.
     * @param event The piston event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPistonRetract(BlockPistonRetractEvent event) {
        BlockMark.PLACED.move(event.getBlocks(), event.getDirection());
    }

    /**
     * Determines whether a material is an ore block.
     * @param type The material.
     * @return true if the material is an ore (or ancient debris).
     */
    static boolean isOre(Material type) {
        return type.name().endsWith("_ORE") || type == Material.ANCIENT_DEBRIS;
    }
}
