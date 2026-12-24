package io.github.mcoriax.mcidentity.bukkit.listeners.utils;

import io.github.mcoriax.mcidentity.bukkit.MCIdentityPlugin;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;

/**
 * Handles a player's death.
 *
 * <p>The worn profession is kept: a profession is never dropped, and the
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
     * @param plugin The plugin instance.
     * @param event The player death event.
     */
    public static void execute(MCIdentityPlugin plugin, PlayerDeathEvent event) {
        Player player = event.getEntity();
        plugin.provider().restoreCurrentValues(player.getUniqueId());
        plugin.visuals().update(player);
        restartEffects(plugin, player);
    }

    /**
     * Starts the effects that death cleared again, once the player is alive.
     * It looks instead of waiting for the respawn event, which Folia does not fire.
     */
    private static void restartEffects(MCIdentityPlugin plugin, Player player) {
        plugin.scheduler().runForEntityLater(player, () -> {
            if (!player.isOnline()) {
                return;
            }
            if (player.isDead()) {
                restartEffects(plugin, player);
            } else {
                plugin.provider().startEffects(player.getUniqueId());
            }
        }, RESPAWN_CHECK_TICKS);
    }
}
