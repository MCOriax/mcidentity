package io.github.mcoriax.mcidentity.tools;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * What the identity tools need from the running server, as plain data.
 *
 * <p>Implemented by the platform module, so this module stays free of every
 * Bukkit, Paper, and Folia type. Implementations must not block the calling
 * thread and must not touch a player entity off its owning thread.</p>
 */
public interface IdentityToolPort {

    /**
     * Checks whether a player is online on this server.
     * @param playerUuid The player's UUID.
     * @return A future holding true when the player is online.
     */
    CompletableFuture<Boolean> isOnlinePlayer(UUID playerUuid);

    /**
     * Reads the player's character.
     * @param playerUuid The player's UUID.
     * @return A future holding the snapshot, or empty when the player's data is not loaded.
     */
    CompletableFuture<Optional<IdentitySnapshot>> activeIdentity(UUID playerUuid);

    /**
     * Takes the worn key off an online player and hands them its item.
     * @param playerUuid The player's UUID.
     * @return A future that completes once it is asked for; the player is told the result.
     */
    CompletableFuture<Void> unwearKey(UUID playerUuid);

    /**
     * @param playerName An online player's exact name.
     * @param amount How many new keys to give, from 1 to 64.
     * @return A future with false when no such player is online.
     */
    CompletableFuture<Boolean> giveKeys(String playerName, int amount);

    /**
     * @param enabled Whether a player who dies drops their key.
     * @return A future that completes once it is saved.
     */
    CompletableFuture<Void> setDropOnDeath(boolean enabled);
}
