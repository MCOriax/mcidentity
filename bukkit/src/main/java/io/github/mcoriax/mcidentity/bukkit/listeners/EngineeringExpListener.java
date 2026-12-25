package io.github.mcoriax.mcidentity.bukkit.listeners;

import io.github.mcoriax.mcidentity.bukkit.util.BlockMark;
import io.github.mcoriax.mcidentity.bukkit.util.ExpAction;
import io.github.mcoriax.mcidentity.bukkit.util.ExperienceManager;
import io.github.mcoriax.mcidentity.bukkit.util.PlayerProximity;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.CreatureSpawnEvent;

import java.util.Set;

/**
 * Handles engineering and mechanics related EXP actions:
 * {@code place_redstone}, {@code create_golem} and {@code activate_conduit}.
 *
 * <p>Block placements are flagged per location so the classic place / break / replace
 * EXP farm is blocked at a fixed spot. Utility golems are not attributed to a player
 * by the Bukkit API, so the reward is credited to the nearest player around the spawn,
 * which is the conventional heuristic for constructed entities.</p>
 */
public class EngineeringExpListener implements Listener {

    /** Maximum distance from a golem spawn to look for the building player. */
    private static final double GOLEM_ATTRIBUTION_RADIUS = 10.0D;

    /**
     * Core redstone component materials. Buttons, pressure plates and powered rails are
     * matched separately by name so the set stays small and version-stable.
     */
    private static final Set<Material> REDSTONE_COMPONENTS = Set.of(
            Material.REDSTONE_WIRE,
            Material.REPEATER,
            Material.COMPARATOR,
            Material.REDSTONE_TORCH,
            Material.REDSTONE_WALL_TORCH,
            Material.REDSTONE_BLOCK,
            Material.REDSTONE_LAMP,
            Material.PISTON,
            Material.STICKY_PISTON,
            Material.OBSERVER,
            Material.DISPENSER,
            Material.DROPPER,
            Material.HOPPER,
            Material.LEVER,
            Material.DAYLIGHT_DETECTOR,
            Material.TARGET,
            Material.TRIPWIRE_HOOK,
            Material.NOTE_BLOCK
    );

    private final ExperienceManager exp;

    /**
     * Creates the listener.
     * @param exp Awards the EXP.
     */
    public EngineeringExpListener(ExperienceManager exp) {
        this.exp = exp;
    }

    /**
     * Awards EXP when a player places a redstone component or a conduit.
     * @param event The block place event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        Player player = event.getPlayer();
        Block block = event.getBlockPlaced();
        Material type = block.getType();

        if (type == Material.CONDUIT) {
            BlockMark.CONDUIT.payOnce(block, () -> exp.awardExp(player, ExpAction.ACTIVATE_CONDUIT));
        } else if (isRedstoneComponent(type)) {
            BlockMark.REDSTONE.payOnce(block, () -> exp.awardExp(player, ExpAction.PLACE_REDSTONE, type.name().toLowerCase()));
        }
    }

    /**
     * Awards EXP to the nearest player when a utility golem is built.
     * @param event The creature spawn event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        CreatureSpawnEvent.SpawnReason reason = event.getSpawnReason();
        if (reason != CreatureSpawnEvent.SpawnReason.BUILD_IRONGOLEM
                && reason != CreatureSpawnEvent.SpawnReason.BUILD_SNOWMAN) {
            return;
        }

        LivingEntity golem = event.getEntity();
        Player builder = PlayerProximity.findNearest(golem.getLocation(), GOLEM_ATTRIBUTION_RADIUS);
        if (builder == null) {
            return;
        }

        exp.awardExp(builder, ExpAction.CREATE_GOLEM, golem.getType().name().toLowerCase());
    }

    /**
     * Determines whether a material is a placeable redstone component.
     * @param type The material.
     * @return true if the material is part of a redstone contraption.
     */
    private boolean isRedstoneComponent(Material type) {
        if (REDSTONE_COMPONENTS.contains(type)) {
            return true;
        }
        String name = type.name();
        return name.endsWith("_BUTTON")
                || name.endsWith("_PRESSURE_PLATE")
                || name.endsWith("_RAIL");
    }
}
