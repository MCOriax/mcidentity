package io.github.mcoriax.mcidentity.api.db;

import io.github.mcoriax.mcidentity.api.model.PlayerStats;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The storage contract every MCIdentity backend implements.
 *
 * <p>Everything a player owns is keyed by the player's own UUID: their stats and unspent stat points.</p>
 *
 * <p>A call that failed fails its future, so an outage is never mistaken for
 * "nothing stored".</p>
 *
 * <p>Several servers may share one storage. Relative changes
 * ({@link #changeStats}, {@link #addStat}) and {@link #replaceProgress} are atomic;
 * {@link #updateStats} and {@link #updateProgress} overwrite whatever is stored.</p>
 */
public interface IMCIdentityDB {

    /**
     * Creates the schema when it is missing and migrates a 4.x schema, where a
     * player's primary identity already used their player UUID, into the
     * player keyed tables.
     * @return A future that completes once the schema is ready.
     */
    CompletableFuture<Void> initializeSchema();

    /**
     * Creates a player's stats row when it does not exist yet; an existing row
     * is left untouched.
     * @param playerUuid The player's UUID.
     * @param stats The starting stats and stat points.
     * @return A future that completes once the row exists.
     */
    CompletableFuture<Void> createPlayer(UUID playerUuid, PlayerStats stats);

    /**
     * Retrieves a player's stats and unspent stat points.
     * @param playerUuid The player's UUID.
     * @return A future with the stats, or empty when the player has no row yet.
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
     *         or the player has no row, and nothing changed.
     */
    CompletableFuture<Optional<PlayerStats>> changeStats(UUID playerUuid, Map<String, Integer> changes);

    /**
     * Releases the backend's threads and connections.
     */
    void shutdown();
}
