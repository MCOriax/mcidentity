package io.github.mcoriax.mcidentity.bukkit.listeners;

import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerRespawnEvent;

/**
 * Restores the player's current health, food, and energy to their maximums when
 * they respawn.
 *
 * <p>The fatal blow leaves the tracked current health at 0, and a starving
 * death leaves current food at 0. Without this listener the zeros survive the
 * death into the respawn and the player comes back at 0% health and food.</p>
 */
public class PlayerRespawnListener implements Listener {

    /**
     * The plugin instance.
     */
    private final MCIdentityLifecycle lifecycle;

    /**
     * Creates a new PlayerRespawnListener.
     * @param lifecycle The services of the running plugin.
     */
    public PlayerRespawnListener(MCIdentityLifecycle lifecycle) {
        this.lifecycle = lifecycle;
    }

    /**
     * Resets the respawning player's current health, food, and energy to the
     * player's maximums after a death, and refreshes the visuals.
     * @param event The player respawn event.
     */
    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        // The way out of the End is a respawn too, and must not heal.
        if (event.getRespawnReason() != PlayerRespawnEvent.RespawnReason.DEATH) {
            return;
        }
        Player player = event.getPlayer();

        lifecycle.provider().restoreCurrentValues(player.getUniqueId());
        // Once the player is alive again, so the vanilla bars show the restored values at once.
        lifecycle.scheduler().runForEntity(player, () -> lifecycle.visuals().update(player));
    }
}
