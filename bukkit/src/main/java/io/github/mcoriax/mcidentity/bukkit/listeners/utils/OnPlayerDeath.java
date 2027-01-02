package io.github.mcoriax.mcidentity.bukkit.listeners.utils;

import java.util.logging.Level;
import java.util.UUID;
import org.bukkit.Bukkit;
import io.github.mcoriax.mcidentity.bukkit.util.LiveValues;
import io.github.mcoriax.mcidentity.bukkit.key.IdentityKeyItem;
import io.github.mcoriax.mcidentity.bukkit.event.MCIdentityKeyUnwearEvent;
import io.github.mcoriax.mcidentity.api.model.KeyCause;
import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;

/**
 * Handles a player's death.
 *
 * <p>The
 * vanilla inventory follows the server's own keep inventory rules. The fatal
 * blow left the tracked health at 0, so the current health, food and energy are
 * restored to their maximums for the respawn.</p>
 */
public final class OnPlayerDeath {

    private static final long RESPAWN_CHECK_TICKS = 10L;

    private OnPlayerDeath() {
    }

    /**
     * Handles the player death event.
     * @param lifecycle The services of the running plugin.
     * @param event The player death event.
     */
    public static void execute(MCIdentityLifecycle lifecycle, PlayerDeathEvent event) {
        Player player = event.getEntity();
        lifecycle.provider().restoreCurrentValues(player.getUniqueId());
        if (lifecycle.provider().isDropOnDeath()) {
            drop(lifecycle, event);
        }
        lifecycle.visuals().update(player);
    }

    private static void drop(MCIdentityLifecycle lifecycle, PlayerDeathEvent event) {
        Player player = event.getEntity();
        UUID playerUuid = player.getUniqueId();
        lifecycle.provider().getSession(playerUuid).ifPresent(session -> {
            event.getDrops().add(IdentityKeyItem.create(session.keyUuid()));
            LiveValues.save(player, session);
            // Gone at once, so nothing hits the stats of a key that lies on the ground.
            lifecycle.provider().dropSession(playerUuid);
            lifecycle.provider().unwearKey(playerUuid, KeyCause.DEATH).whenComplete((key, error) -> {
                    if (error != null) {
                        lifecycle.plugin().getLogger().log(Level.WARNING,
                            "Failed to take the key off " + player.getName() + " on death", error);
                    }
                });
            Bukkit.getPluginManager().callEvent(
                new MCIdentityKeyUnwearEvent(player, session.keyUuid(), KeyCause.DEATH));
        });
    }
}
