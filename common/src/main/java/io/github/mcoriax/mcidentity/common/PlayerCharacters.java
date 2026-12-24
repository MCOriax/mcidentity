package io.github.mcoriax.mcidentity.common;

import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;
import io.github.mcoriax.mcidentity.api.model.ActionType;
import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;
import io.github.mcoriax.mcidentity.api.model.ProfessionDefinition;
import io.github.mcoriax.mcidentity.api.model.ProfessionProgress;
import io.github.mcoriax.mcidentity.common.model.ProfessionProgressRecord;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Keeps the stored character of a player and their RAM session in step.
 *
 * <p>Internal: {@link MCIdentityProvider} owns the one instance and is the way in.</p>
 */
final class PlayerCharacters {

    private final IMCIdentityDB database;
    private final SessionCache sessions;
    private final IdentityServer server;

    PlayerCharacters(IMCIdentityDB database, SessionCache sessions, IdentityServer server) {
        this.database = database;
        this.sessions = sessions;
        this.server = server;
    }

    CompletableFuture<Void> setActiveProfession(UUID playerUuid, String professionCode) {
        String code = ProfessionDefinition.normalize(professionCode);
        return database.setActiveProfession(playerUuid, code)
            .thenCompose(v -> progressOrStarting(playerUuid, code))
            .thenAccept(progress -> {
                sessions.update(playerUuid, session -> session.withProfession(code, progress));
                server.professionChanged(playerUuid);
            });
    }

    CompletableFuture<Optional<ProfessionProgress>> getProgress(UUID playerUuid, String professionCode) {
        return database.getProgress(playerUuid, ProfessionDefinition.normalize(professionCode));
    }

    /** RAM first, so the display moves at once and a slow write never puts an older value back. */
    CompletableFuture<Void> updateProgress(UUID playerUuid, String professionCode, ProfessionProgress progress) {
        String code = ProfessionDefinition.normalize(professionCode);
        sessions.update(playerUuid, session -> session.professionCode().equals(code)
            ? session.withProgress(progress) : session);
        return database.updateProgress(playerUuid, code, progress);
    }

    /** RAM first, for the same reason as {@link #updateProgress}. */
    CompletableFuture<Void> updateStats(UUID playerUuid, PlayerStats stats) {
        sessions.update(playerUuid, session -> session.withStats(stats));
        return database.updateStats(playerUuid, stats);
    }

    /** Storage adds the amount, so an online player's stats are read back into the session. */
    CompletableFuture<Void> addStat(UUID playerUuid, String statKey, int amount) {
        return database.addStat(playerUuid, statKey.toLowerCase(Locale.ROOT), amount)
            .thenCompose(v -> sessions.get(playerUuid).isEmpty()
                ? CompletableFuture.completedFuture(Optional.<PlayerStats>empty())
                : database.getStats(playerUuid))
            .thenAccept(optStats -> optStats.ifPresent(stats ->
                sessions.update(playerUuid, session -> session.withStats(stats))));
    }

    CompletableFuture<Integer> getStat(UUID playerUuid, String statKey) {
        return database.getStat(playerUuid, statKey.toLowerCase(Locale.ROOT));
    }

    CompletableFuture<Void> logAction(UUID playerUuid, String professionCode, ActionType actionType) {
        return database.logAction(playerUuid, ProfessionDefinition.normalize(professionCode), actionType);
    }

    CompletableFuture<Optional<ActiveProfessionSession>> loadSession(UUID playerUuid) {
        return database.getActiveProfession(playerUuid).thenCompose(optCode -> {
            String code = ProfessionDefinition.normalize(optCode.orElse(BaseProfession.CODE));
            CompletableFuture<ProfessionProgress> progressFuture = progressOrStarting(playerUuid, code);
            CompletableFuture<Optional<PlayerStats>> statsFuture = database.getStats(playerUuid);
            return progressFuture.thenCombine(statsFuture, (progress, optStats) -> optStats.map(stats -> {
                ActiveProfessionSession session = new ActiveProfessionSession(playerUuid, code, progress, stats,
                    stats.getHealth(), stats.getEnergy(), stats.getFood());
                sessions.put(session);
                server.professionChanged(playerUuid);
                return session;
            }));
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
    private CompletableFuture<ProfessionProgress> progressOrStarting(UUID playerUuid, String professionCode) {
        return database.getProgress(playerUuid, professionCode)
            .thenApply(opt -> opt.orElseGet(ProfessionProgressRecord::starting));
    }
}
