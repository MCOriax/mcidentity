package io.github.mcoriax.mcidentity.bukkit.listeners.utils;

import io.github.mcoriax.mcidentity.bukkit.MCIdentityPlugin;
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
     * @param plugin The plugin instance.
     * @param event The player quit event.
     */
    public static void execute(MCIdentityPlugin plugin, PlayerQuitEvent event) {
        UUID playerUuid = event.getPlayer().getUniqueId();
        plugin.passiveExp().flush(playerUuid);
        plugin.provider().stopEffects(playerUuid);
        plugin.provider().removeSession(playerUuid);
        plugin.visuals().forget(playerUuid);
    }
}
