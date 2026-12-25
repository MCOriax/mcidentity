package io.github.mcoriax.mcidentity.common;

import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;
import io.github.mcoriax.mcidentity.api.model.ActionType;
import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;
import io.github.mcoriax.mcidentity.api.model.ProfessionDefinition;
import io.github.mcoriax.mcidentity.api.model.ProfessionProgress;
import io.github.mcoriax.mcidentity.common.model.ProfessionProgressRecord;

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
    private final IdentityServer server;

    PlayerCharacters(OrderedPlayerDB database, SessionCache sessions, IdentityServer server) {
        this.database = database;
        this.sessions = sessions;
        this.server = server;
    }

    CompletableFuture<Void> setActiveProfession(UUID playerUuid, String professionCode) {
        String code = ProfessionDefinition.normalize(professionCode);
        return database.inOneTurn(playerUuid, db -> db.setActiveProfession(playerUuid, code)
                .thenCompose(v -> progressOrStarting(db, playerUuid, code))
                .thenAccept(progress -> sessions.update(playerUuid, session -> session.withProfession(code, progress))))
            .thenRun(() -> server.professionChanged(playerUuid));
    }

    CompletableFuture<Optional<ProfessionProgress>> getProgress(UUID playerUuid, String professionCode) {
        return database.getProgress(playerUuid, ProfessionDefinition.normalize(professionCode));
    }

    /** Every change reaches RAM only after storage accepted it, in the same turn, so RAM never holds an older value. */
    CompletableFuture<Void> updateProgress(UUID playerUuid, String professionCode, ProfessionProgress progress) {
        String code = ProfessionDefinition.normalize(professionCode);
        return database.inOneTurn(playerUuid, db -> db.updateProgress(playerUuid, code, progress)
            .thenRun(() -> sessions.update(playerUuid, session -> session.professionCode().equals(code)
                ? session.withProgress(progress) : session)));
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

    CompletableFuture<Void> logAction(UUID playerUuid, String professionCode, ActionType actionType) {
        return database.logAction(playerUuid, ProfessionDefinition.normalize(professionCode), actionType);
    }

    /**
     * Puts a player online.
     * @param playerUuid The player's UUID.
     * @param liveValues Sets what the player has left of health, energy and food in a session where all are full.
     */
    CompletableFuture<Optional<ActiveProfessionSession>> loadSession(UUID playerUuid,
                                                                    UnaryOperator<ActiveProfessionSession> liveValues) {
        return database.inOneTurn(playerUuid, db -> db.getActiveProfession(playerUuid).thenCompose(stored -> {
            String code = ProfessionDefinition.normalize(stored.orElse(BaseProfession.CODE));
            return progressOrStarting(db, playerUuid, code).thenCompose(progress -> db.getStats(playerUuid)
                .thenApply(found -> found.map(stats -> {
                    ActiveProfessionSession session = liveValues.apply(new ActiveProfessionSession(playerUuid, code,
                        progress, stats, stats.getHealth(), stats.getEnergy(), stats.getFood()));
                    sessions.put(session);
                    return session;
                })));
        })).thenApply(session -> {
            session.ifPresent(loaded -> server.professionChanged(playerUuid));
            return session;
        });
    }

    /** Fills the live health, energy and food up to the player's stats. */
    void restoreCurrentValues(UUID playerUuid) {
        sessions.update(playerUuid, session -> session
            .withCurrentHealth(session.stats().getHealth())
            .withCurrentEnergy(session.stats().getEnergy())
            .withCurrentFood(session.stats().getFood()));
    }

    /** A profession the player never wore has no stored progress. */
    private static CompletableFuture<ProfessionProgress> progressOrStarting(IMCIdentityDB db, UUID playerUuid,
                                                                            String professionCode) {
        return db.getProgress(playerUuid, professionCode)
            .thenApply(opt -> opt.orElseGet(ProfessionProgressRecord::starting));
    }
}
