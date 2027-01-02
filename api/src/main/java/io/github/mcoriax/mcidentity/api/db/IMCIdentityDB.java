package io.github.mcoriax.mcidentity.api.db;

import io.github.mcoriax.mcidentity.api.model.KeyCause;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The storage contract every MCIdentity backend implements.
 *
 * <p>Stats and stat points belong to an identity key, not to a player. A player wears at most one key, a key is worn
 * by at most one player, and the stat methods here that take a player's UUID act on the key that player wears. A
 * player who wears none has no stats: reads answer nothing and changes change nothing.</p>
 *
 * <p>A call that failed fails its future, so an outage is never mistaken for
 * "nothing stored".</p>
 *
 * <p>Several servers may share one storage. Wearing, taking off and relative changes
 * ({@link #changeStats}, {@link #addStat}) are atomic; {@link #updateStats} overwrites whatever is stored.</p>
 */
public interface IMCIdentityDB {

    /**
     * Creates the schema when it is missing.
     * @return A future that completes once the schema is ready.
     */
    CompletableFuture<Void> initializeSchema();

    /**
     * Stores a new identity key that nobody wears.
     * @param keyUuid The key's UUID.
     * @param stats The starting stats and stat points.
     * @return A future that completes once the key exists.
     */
    CompletableFuture<Void> createKey(UUID keyUuid, PlayerStats stats);

    /**
     * @param playerUuid The player's UUID.
     * @return A future with the key the player wears, or empty when they wear none.
     */
    CompletableFuture<Optional<UUID>> getWornKey(UUID playerUuid);

    /**
     * Puts a key that nobody wears on a player who wears none.
     * @param playerUuid The player's UUID.
     * @param keyUuid The key's UUID.
     * @return A future with false when the key is unknown or already worn, and nothing changed. It fails when the
     *         player already wears a key.
     */
    CompletableFuture<Boolean> wearKey(UUID playerUuid, UUID keyUuid);

    /**
     * Takes the worn key off a player.
     * @param playerUuid The player's UUID.
     * @param cause Why it came off, for the log.
     * @return A future with the key that came off, or empty when the player wore none.
     */
    CompletableFuture<Optional<UUID>> unwearKey(UUID playerUuid, KeyCause cause);

    /**
     * @return A future with whether a player who dies drops their worn key. False until someone turns it on.
     */
    CompletableFuture<Boolean> getDropOnDeath();

    /**
     * @param enabled Whether a player who dies drops their worn key, on every server that shares this storage.
     * @return A future that completes once it is saved.
     */
    CompletableFuture<Void> setDropOnDeath(boolean enabled);

    /**
     * Retrieves a player's stats and unspent stat points.
     * @param playerUuid The player's UUID.
     * @return A future with the stats, or empty when the player wears no key.
     */
    CompletableFuture<Optional<PlayerStats>> getStats(UUID playerUuid);

    /**
     * Reads one stat of a player.
     * @param playerUuid The player's UUID.
     * @param statKey A validated stat name.
     * @return A future with the value, or zero when unknown.
     */
    CompletableFuture<Integer> getStat(UUID playerUuid, String statKey);

    /**
     * Overwrites a player's stats and unspent stat points.
     * @param playerUuid The player's UUID.
     * @param stats The new stats.
     * @return A future that completes once the write finishes.
     */
    CompletableFuture<Void> updateStats(UUID playerUuid, PlayerStats stats);

    /**
     * Adds to one stat of a player.
     * @param playerUuid The player's UUID.
     * @param statKey A validated stat name.
     * @param amount The amount to add.
     * @return A future that completes once the write finishes.
     */
    CompletableFuture<Void> addStat(UUID playerUuid, String statKey, int amount);

    /**
     * Adds to several stats at once, all or nothing.
     * @param playerUuid The player's UUID.
     * @param changes The amount to add, negative to take away, by validated stat name or {@code stat_points}.
     * @return A future with every stat after the change, or empty when a value would fall below zero
     *         or the player wears no key, and nothing changed.
     */
    CompletableFuture<Optional<PlayerStats>> changeStats(UUID playerUuid, Map<String, Integer> changes);

    /**
     * Releases the backend's threads and connections.
     */
    void shutdown();
}
