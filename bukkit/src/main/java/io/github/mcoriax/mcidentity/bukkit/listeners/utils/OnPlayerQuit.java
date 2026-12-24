package io.github.mcoriax.mcidentity.bukkit.listeners.utils;

import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import org.bukkit.event.player.PlayerQuitEvent;

import java.util.UUID;

/**
 * Handles a player leaving.
 */
public final class OnPlayerQuit {

    private OnPlayerQuit() {
    }

    /**
     * Handles the player quit event. The player's buffered passive EXP is
     * flushed to the database before their session leaves RAM.
     * @param lifecycle The services of the running plugin.
     * @param event The player quit event.
     */
    public static void execute(MCIdentityLifecycle lifecycle, PlayerQuitEvent event) {
        UUID playerUuid = event.getPlayer().getUniqueId();
        lifecycle.passiveExp().flush(playerUuid);
        lifecycle.provider().stopEffects(playerUuid);
        lifecycle.provider().removeSession(playerUuid);
        lifecycle.visuals().forget(playerUuid);
    }
}
