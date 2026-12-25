package io.github.mcoriax.mcidentity.bukkit.listeners;

import io.github.mcoriax.mcidentity.bukkit.util.CooldownTracker;
import io.github.mcoriax.mcidentity.bukkit.util.ExpAction;
import io.github.mcoriax.mcidentity.bukkit.util.ExperienceManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

/**
 * Handles survival and resilience related EXP actions:
 * {@code sleep_in_bed} and {@code extinguish_fire}.
 *
 * <p>Sleeping and fire extinguishing are rate-limited per player so that climbing in
 * and out of a bed or igniting and putting out fire cannot be farmed.</p>
 */
public class SurvivalExpListener implements Listener {

    private final ExperienceManager exp;

    /**
     * Cooldown for bed-sleep rewards.
     */
    private final CooldownTracker sleepCooldown = new CooldownTracker(30_000L);
    /**
     * Cooldown for fire-extinguish rewards.
     */
    private final CooldownTracker extinguishCooldown = new CooldownTracker(3_000L);

    /**
     * Creates the listener.
     * @param exp Awards the EXP.
     */
    public SurvivalExpListener(ExperienceManager exp) {
        this.exp = exp;
    }

    /**
     * Awards EXP when a player successfully lies down to sleep.
     * @param event The player bed enter event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onBedEnter(PlayerBedEnterEvent event) {
        // Only a successful entry counts as actually going to sleep.
        if (event.getBedEnterResult() != PlayerBedEnterEvent.BedEnterResult.OK) {
            return;
        }

        Player player = event.getPlayer();
        if (!sleepCooldown.tryAcquire(player.getUniqueId())) {
            return;
        }

        exp.awardExp(player, ExpAction.SLEEP_IN_BED);
    }

    /**
     * Awards EXP when a player extinguishes a fire block.
     * @param event The block break event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onExtinguishFire(BlockBreakEvent event) {
        Material type = event.getBlock().getType();
        if (type != Material.FIRE && type != Material.SOUL_FIRE) {
            return;
        }

        Player player = event.getPlayer();
        // Anti-exploit: rate-limit to defeat the ignite / extinguish farm.
        if (!extinguishCooldown.tryAcquire(player.getUniqueId())) {
            return;
        }

        exp.awardExp(player, ExpAction.EXTINGUISH_FIRE, type.name().toLowerCase());
    }

    /**
     * Clears tracked cooldown state when a player leaves the server.
     * @param event The player quit event.
     */
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        sleepCooldown.clear(id);
        extinguishCooldown.clear(id);
    }
}
