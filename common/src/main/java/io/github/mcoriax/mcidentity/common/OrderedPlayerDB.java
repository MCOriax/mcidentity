package io.github.mcoriax.mcidentity.common;

import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;
import io.github.mcoriax.mcidentity.api.model.KeyCause;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * Puts the calls of each player to a storage backend in order, so a read sees
 * every write made before it and the newest value is the one that stays.
 */
final class OrderedPlayerDB implements IMCIdentityDB {

    private static final long STOP_WAIT_SECONDS = 10L;

    private final IMCIdentityDB database;
    private final PlayerQueue queue = new PlayerQueue();

    OrderedPlayerDB(IMCIdentityDB database) {
        this.database = database;
    }

    /**
     * Runs several calls for one player as one turn, so no other call comes between them.
     * @param playerUuid The player's UUID.
     * @param work Gets the storage to call. It must not use this object, which would wait for itself.
     * @param <T> The result type.
     * @return The outcome of the work.
     */
    <T> CompletableFuture<T> inOneTurn(UUID playerUuid, Function<IMCIdentityDB, CompletableFuture<T>> work) {
        return queue.run(playerUuid, () -> work.apply(database));
    }

    @Override
    public CompletableFuture<Optional<PlayerStats>> changeStats(UUID playerUuid, Map<String, Integer> changes) {
        return queue.run(playerUuid, () -> database.changeStats(playerUuid, changes));
    }

    @Override
    public CompletableFuture<Void> createKey(UUID keyUuid, PlayerStats stats) {
        return queue.run(keyUuid, () -> database.createKey(keyUuid, stats));
    }

    @Override
    public CompletableFuture<Optional<UUID>> getWornKey(UUID playerUuid) {
        return queue.run(playerUuid, () -> database.getWornKey(playerUuid));
    }

    @Override
    public CompletableFuture<Boolean> wearKey(UUID playerUuid, UUID keyUuid) {
        return queue.run(playerUuid, () -> database.wearKey(playerUuid, keyUuid));
    }

    @Override
    public CompletableFuture<Optional<UUID>> unwearKey(UUID playerUuid, KeyCause cause) {
        return queue.run(playerUuid, () -> database.unwearKey(playerUuid, cause));
    }

    @Override
    public CompletableFuture<Boolean> getDropOnDeath() {
        return database.getDropOnDeath();
    }

    @Override
    public CompletableFuture<Void> setDropOnDeath(boolean enabled) {
        return database.setDropOnDeath(enabled);
    }

    @Override
    public CompletableFuture<Optional<PlayerStats>> getStats(UUID playerUuid) {
        return queue.run(playerUuid, () -> database.getStats(playerUuid));
    }

    @Override
    public CompletableFuture<Integer> getStat(UUID playerUuid, String statKey) {
        return queue.run(playerUuid, () -> database.getStat(playerUuid, statKey));
    }

    @Override
    public CompletableFuture<Void> updateStats(UUID playerUuid, PlayerStats stats) {
        return queue.run(playerUuid, () -> database.updateStats(playerUuid, stats));
    }

    @Override
    public CompletableFuture<Void> addStat(UUID playerUuid, String statKey, int amount) {
        return queue.run(playerUuid, () -> database.addStat(playerUuid, statKey, amount));
    }

    @Override
    public CompletableFuture<Void> initializeSchema() {
        return database.initializeSchema();
    }

    /** Waits for the queued calls first: the backend accepts none once it closes. */
    @Override
    public void shutdown() {
        queue.drained().completeOnTimeout(null, STOP_WAIT_SECONDS, TimeUnit.SECONDS).join();
        database.shutdown();
    }
}
