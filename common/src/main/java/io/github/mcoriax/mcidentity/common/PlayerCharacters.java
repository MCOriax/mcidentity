package io.github.mcoriax.mcidentity.common;

import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;
import io.github.mcoriax.mcidentity.api.model.IdentitySession;
import io.github.mcoriax.mcidentity.api.model.KeyCause;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.UnaryOperator;

/**
 * Keeps the stored character of a player and their RAM session in step.
 *
 * <p>Internal: {@link MCIdentityProvider} owns the one instance and is the way in.</p>
 */
final class PlayerCharacters {

    private final OrderedPlayerDB database;
    private final SessionCache sessions;

    PlayerCharacters(OrderedPlayerDB database, SessionCache sessions) {
        this.database = database;
        this.sessions = sessions;
    }

    CompletableFuture<Void> updateStats(UUID playerUuid, PlayerStats stats) {
        return database.inOneTurn(playerUuid, db -> db.updateStats(playerUuid, stats)
            .thenRun(() -> show(playerUuid, stats)));
    }

    CompletableFuture<Optional<PlayerStats>> changeStats(UUID playerUuid, Map<String, Integer> changes) {
        return database.inOneTurn(playerUuid, db -> db.changeStats(playerUuid, changes)
            .thenApply(changed -> {
                changed.ifPresent(stats -> show(playerUuid, stats));
                return changed;
            }));
    }

    /** Storage adds the amount, so an online player's stats are read back into the session. */
    CompletableFuture<Void> addStat(UUID playerUuid, String statKey, int amount) {
        return database.inOneTurn(playerUuid, db -> db.addStat(playerUuid, statKey.toLowerCase(Locale.ROOT), amount)
            .thenCompose(v -> sessions.get(playerUuid).isEmpty()
                ? CompletableFuture.completedFuture(Optional.<PlayerStats>empty())
                : db.getStats(playerUuid))
            .thenAccept(stored -> stored.ifPresent(stats -> show(playerUuid, stats))));
    }

    private void show(UUID playerUuid, PlayerStats stats) {
        sessions.update(playerUuid, session -> session.withStats(stats));
    }

    CompletableFuture<Integer> getStat(UUID playerUuid, String statKey) {
        return database.getStat(playerUuid, statKey.toLowerCase(Locale.ROOT));
    }

    /**
     * Puts a player online.
     * @param playerUuid The player's UUID.
     * @param liveValues Sets what the player has left of health, energy and food in a session where all are full.
     */
    CompletableFuture<Optional<IdentitySession>> loadSession(UUID playerUuid,
                                                          UnaryOperator<IdentitySession> liveValues) {
        return database.inOneTurn(playerUuid, db -> load(db, playerUuid, liveValues));
    }

    /** Wears the key and loads its session, unless the player wears one already. */
    CompletableFuture<Boolean> wear(UUID playerUuid, UUID keyUuid, UnaryOperator<IdentitySession> liveValues) {
        return database.inOneTurn(playerUuid, db -> db.getWornKey(playerUuid)
            .thenCompose(worn -> worn.isPresent()
                ? CompletableFuture.completedFuture(false)
                : db.wearKey(playerUuid, keyUuid))
            .thenCompose(wears -> wears
                ? load(db, playerUuid, liveValues).thenApply(session -> true)
                : CompletableFuture.completedFuture(false)));
    }

    CompletableFuture<Optional<UUID>> unwear(UUID playerUuid, KeyCause cause) {
        return database.inOneTurn(playerUuid, db -> db.unwearKey(playerUuid, cause)
            .thenApply(key -> {
                sessions.remove(playerUuid);
                return key;
            }));
    }

    private CompletableFuture<Optional<IdentitySession>> load(IMCIdentityDB db, UUID playerUuid,
                                                          UnaryOperator<IdentitySession> liveValues) {
        return db.getWornKey(playerUuid).thenCompose(worn -> worn.isEmpty()
            ? CompletableFuture.completedFuture(Optional.empty())
            : db.getStats(playerUuid).thenApply(found -> found.map(stats -> {
                IdentitySession session = liveValues.apply(new IdentitySession(playerUuid, worn.get(), stats,
                    stats.getHealth(), stats.getEnergy(), stats.getFood()));
                sessions.put(session);
                return session;
            })));
    }

    void restoreCurrentValues(UUID playerUuid) {
        sessions.update(playerUuid, session -> session
            .withCurrentHealth(session.stats().getHealth())
            .withCurrentEnergy(session.stats().getEnergy())
            .withCurrentFood(session.stats().getFood()));
    }
}
