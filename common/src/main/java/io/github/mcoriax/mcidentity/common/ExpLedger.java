package io.github.mcoriax.mcidentity.common;

import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;
import io.github.mcoriax.mcidentity.api.model.ProfessionDefinition;
import io.github.mcoriax.mcidentity.api.model.ProfessionProgress;
import io.github.mcoriax.mcidentity.common.db.StatKeys;
import io.github.mcoriax.mcidentity.common.model.ProfessionProgressRecord;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

/**
 * Adds earned EXP to what storage holds, and pays the stat points of new levels.
 *
 * <p>A gain is added to the stored progress and not to the progress in RAM, so
 * two servers, or two threads, never overwrite each other. The level is only
 * counted when storage accepted it, so it pays its stat points once. A gain
 * that could not be stored stays here for the next try.</p>
 */
final class ExpLedger {

    private static final int MAX_ATTEMPTS = 10;

    private final OrderedPlayerDB database;
    private final SessionCache sessions;
    private final ProfessionRegistry professions;
    private final IdentityServer server;

    /** EXP that is not stored yet. Guarded by this. */
    private final Map<Account, Integer> waiting = new HashMap<>();

    /** Stat points of stored levels that are not stored yet. */
    private final Map<UUID, Integer> owedPoints = new ConcurrentHashMap<>();

    /** The writes that wait for their turn. They take every gain made until then. */
    private final Map<Account, CompletableFuture<Void>> queued = new ConcurrentHashMap<>();

    ExpLedger(OrderedPlayerDB database, SessionCache sessions, ProfessionRegistry professions, IdentityServer server) {
        this.database = database;
        this.sessions = sessions;
        this.professions = professions;
        this.server = server;
    }

    private record Account(UUID playerUuid, String professionCode) {
    }

    /**
     * Adds EXP. An online player sees it at once.
     * @param playerUuid The player's UUID.
     * @param professionCode The profession that gains it.
     * @param exp The EXP, above zero.
     * @return A future that completes once it is stored.
     */
    CompletableFuture<Void> add(UUID playerUuid, String professionCode, int exp) {
        Account account = new Account(playerUuid, ProfessionDefinition.normalize(professionCode));
        synchronized (this) {
            waiting.merge(account, exp, ExpLedger::saturatedSum);
            show(account, null, exp);
        }
        return store(account);
    }

    /** Tries again to store what a failure left behind. */
    void retry() {
        List<Account> left;
        synchronized (this) {
            left = List.copyOf(waiting.keySet());
        }
        left.forEach(this::store);
        owedPoints.keySet().forEach(playerUuid -> store(new Account(playerUuid, BaseProfession.CODE)));
    }

    /** {@return how many players have EXP or stat points that are not stored} */
    synchronized long unstored() {
        return Stream.concat(waiting.keySet().stream().map(Account::playerUuid),
            owedPoints.keySet().stream()).distinct().count();
    }

    private CompletableFuture<Void> store(Account account) {
        CompletableFuture<Void> own = new CompletableFuture<>();
        CompletableFuture<Void> earlier = queued.putIfAbsent(account, own);
        if (earlier != null) {
            return earlier;
        }
        database.inOneTurn(account.playerUuid(), db -> {
            queued.remove(account);
            return addWaiting(db, account).thenCompose(done -> payPoints(db, account.playerUuid()));
        }).whenComplete((done, error) -> {
            if (error == null) {
                own.complete(null);
            } else {
                own.completeExceptionally(error);
            }
        });
        return own;
    }

    private CompletableFuture<Void> addWaiting(IMCIdentityDB db, Account account) {
        Integer gained;
        synchronized (this) {
            gained = waiting.remove(account);
        }
        if (gained == null) {
            return CompletableFuture.completedFuture(null);
        }
        // shortcut: a write that was done but whose answer got lost is added again, and its level pays no points;
        // an operation id in the storage contract would close that.
        return attempt(db, account, gained, MAX_ATTEMPTS).whenComplete((done, error) -> {
            if (error != null) {
                synchronized (this) {
                    waiting.merge(account, gained, ExpLedger::saturatedSum);
                }
            }
        });
    }

    private CompletableFuture<Void> attempt(IMCIdentityDB db, Account account, int gained, int attempts) {
        return db.getProgress(account.playerUuid(), account.professionCode()).thenCompose(stored -> {
            ProfessionProgress before = stored.orElseGet(ProfessionProgressRecord::starting);
            ProfessionProgressRecord after = advance(before, gained, professions.get(account.professionCode()));
            if (stored.isPresent() && after.level() == before.getLevel() && after.exp() == before.getExp()) {
                return CompletableFuture.completedFuture(null);
            }
            return db.replaceProgress(account.playerUuid(), account.professionCode(), stored, after).thenCompose(replaced -> {
                if (replaced) {
                    stored(account, before.getLevel(), after);
                    return CompletableFuture.completedFuture(null);
                }
                return attempts > 1 ? attempt(db, account, gained, attempts - 1) : CompletableFuture.failedFuture(
                    new IllegalStateException("Another server keeps changing the progress of " + account.playerUuid()));
            });
        });
    }

    private void stored(Account account, int levelBefore, ProfessionProgressRecord after) {
        synchronized (this) {
            show(account, after, waiting.getOrDefault(account, 0));
        }
        int levels = after.level() - levelBefore;
        if (levels > 0) {
            owedPoints.merge(account.playerUuid(), levels * BaseProfession.STAT_POINTS_PER_LEVEL, ExpLedger::saturatedSum);
            server.levelChanged(account.playerUuid(), account.professionCode(), levelBefore, after.level());
        }
    }

    private CompletableFuture<Void> payPoints(IMCIdentityDB db, UUID playerUuid) {
        Integer points = owedPoints.remove(playerUuid);
        if (points == null) {
            return CompletableFuture.completedFuture(null);
        }
        return db.changeStats(playerUuid, Map.of(StatKeys.STAT_POINTS, points)).whenComplete((stats, error) -> {
            if (error != null) {
                owedPoints.merge(playerUuid, points, ExpLedger::saturatedSum);
            } else {
                stats.ifPresent(now -> sessions.update(playerUuid, session -> session.withStats(now)));
            }
        }).thenApply(stats -> null);
    }

    /** Shows an online player who wears the profession the progress, null for what they have, with a gain on top. */
    private void show(Account account, ProfessionProgress progress, int gained) {
        sessions.update(account.playerUuid(), session -> session.professionCode().equals(account.professionCode())
            ? session.withProgress(advance(Optional.ofNullable(progress).orElse(session.progress()), gained,
                professions.get(account.professionCode())))
            : session);
    }

    static ProfessionProgressRecord advance(ProfessionProgress progress, int expGained, ProfessionDefinition profession) {
        int level = progress.getLevel();
        long exp = (long) progress.getExp() + expGained;
        while (profession.expPerLevel() > 0 && exp >= profession.expPerLevel() && level < profession.maxLevel()) {
            exp -= profession.expPerLevel();
            level++;
        }
        return new ProfessionProgressRecord(level, level >= profession.maxLevel() ? 0 : (int) Math.min(exp, Integer.MAX_VALUE));
    }

    private static int saturatedSum(int a, int b) {
        return (int) Math.min((long) a + b, Integer.MAX_VALUE);
    }
}
