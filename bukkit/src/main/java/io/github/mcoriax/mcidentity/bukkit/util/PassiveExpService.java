package io.github.mcoriax.mcidentity.bukkit.util;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformTask;
import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;
import io.github.mcoriax.mcidentity.api.model.ProfessionProgress;
import io.github.mcoriax.mcidentity.bukkit.MCIdentityPlugin;
import io.github.mcoriax.mcidentity.common.BaseProfession;
import io.github.mcoriax.mcidentity.common.MCIdentityManager;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import io.github.mcoriax.mcidentity.common.model.ProfessionProgressRecord;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * Grants passive playtime EXP to the player's base {@code player} profession.
 *
 * <p>One EXP accrues per online second, whichever profession is worn, and the
 * base profession levels at {@link BaseProfession#EXP_PER_LEVEL} EXP per level,
 * without a cap. Each level grants {@link BaseProfession#STAT_POINTS_PER_LEVEL}
 * stat points to the player's own stats.</p>
 *
 * <p>The EXP is buffered in memory and written in bulk every five minutes, when
 * a player quits, and when the plugin disables.</p>
 */
public final class PassiveExpService {

    private static final long TICK_PERIOD_MILLIS = 1_000L;
    private static final long FLUSH_PERIOD_MILLIS = 5 * 60 * 1_000L;
    private static final long STOP_WAIT_SECONDS = 10L;

    private final MCIdentityPlugin plugin;

    /** EXP earned and not stored yet, by player UUID. */
    private final Map<UUID, Integer> buffer = new ConcurrentHashMap<>();

    private PlatformTask tickTask;
    private PlatformTask flushTask;

    /**
     * Creates the service, without starting it.
     * @param plugin The plugin.
     */
    public PassiveExpService(MCIdentityPlugin plugin) {
        this.plugin = plugin;
    }

    /** Starts the EXP tick and the periodic bulk write. */
    public void start() {
        tickTask = plugin.scheduler().runAsyncTimer(this::tick, TICK_PERIOD_MILLIS, TICK_PERIOD_MILLIS);
        flushTask = plugin.scheduler().runAsyncTimer(this::flushAll, FLUSH_PERIOD_MILLIS, FLUSH_PERIOD_MILLIS);
    }

    /** Stops the tasks and stores everything still buffered, waiting briefly for the writes. */
    public void stop() {
        tickTask.cancel();
        flushTask.cancel();
        try {
            flushAll().get(STOP_WAIT_SECONDS, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            warnFlushIncomplete(e);
        } catch (Exception e) {
            warnFlushIncomplete(e);
        }
    }

    private void warnFlushIncomplete(Exception cause) {
        plugin.getLogger().warning("Passive EXP flush on shutdown did not complete: " + cause.getMessage());
    }

    /**
     * Stores the buffered EXP of one player.
     * @param playerUuid The player's UUID.
     * @return Completes when the EXP is stored, or is back in the buffer after a failed write.
     */
    public CompletableFuture<Void> flush(UUID playerUuid) {
        if (!MCIdentityProvider.hasDatabase()) {
            return CompletableFuture.completedFuture(null);
        }
        Integer pending = buffer.remove(playerUuid);
        if (pending == null) {
            return CompletableFuture.completedFuture(null);
        }
        return creditExp(playerUuid, pending).exceptionally(ex -> {
            // Storage refused the write: keep the EXP for the next flush.
            buffer.merge(playerUuid, pending, Integer::sum);
            return null;
        });
    }

    private CompletableFuture<Void> flushAll() {
        return CompletableFuture.allOf(buffer.keySet().stream().map(this::flush).toArray(CompletableFuture[]::new));
    }

    /**
     * Credits EXP to the base profession and grants the stat points of the levels gained.
     * @param playerUuid The player's UUID.
     * @param gained The EXP.
     * @return Completes when storage is updated.
     */
    private CompletableFuture<Void> creditExp(UUID playerUuid, int gained) {
        MCIdentityProvider provider = MCIdentityProvider.instance;
        return provider.getProgress(playerUuid, BaseProfession.CODE).thenCompose(optProgress -> {
            ProfessionProgress progress = optProgress.orElseGet(ProfessionProgressRecord::starting);
            long exp = (long) progress.getExp() + gained;
            int levelsGained = (int) (exp / BaseProfession.EXP_PER_LEVEL);
            int level = progress.getLevel() + levelsGained;
            ProfessionProgressRecord updated = new ProfessionProgressRecord(level, (int) (exp % BaseProfession.EXP_PER_LEVEL));

            CompletableFuture<Void> write = provider.updateProgress(playerUuid, BaseProfession.CODE, updated);
            if (levelsGained <= 0) {
                return write;
            }
            return write
                .thenCompose(v -> grantStatPoints(provider, playerUuid, levelsGained * BaseProfession.STAT_POINTS_PER_LEVEL))
                .thenRun(() -> announceLevelUp(playerUuid, level));
        });
    }

    /**
     * Adds stat points to the player's stats, reading the cached session first
     * so a point spent a moment ago is not overwritten by an older stored row.
     * @param provider The provider.
     * @param playerUuid The player's UUID.
     * @param points The stat points to add.
     * @return Completes when the stats are stored.
     */
    private static CompletableFuture<Void> grantStatPoints(MCIdentityProvider provider, UUID playerUuid, int points) {
        Optional<PlayerStats> cached = MCIdentityManager.getSession(playerUuid).map(ActiveProfessionSession::stats);
        CompletableFuture<Optional<PlayerStats>> statsFuture = cached.isPresent()
            ? CompletableFuture.completedFuture(cached)
            : provider.getStats(playerUuid);
        return statsFuture.thenCompose(optStats -> {
            if (optStats.isEmpty()) {
                return CompletableFuture.completedFuture(null);
            }
            PlayerStats stats = optStats.get();
            return provider.updateStats(playerUuid,
                PlayerStatsRecord.copyOf(stats).withStatPoints(stats.getStatPoints() + points));
        });
    }

    private void announceLevelUp(UUID playerUuid, int level) {
        Player player = Bukkit.getPlayer(playerUuid);
        // A disabled plugin cannot schedule: the flush on shutdown levels silently.
        if (player != null && plugin.isEnabled()) {
            plugin.scheduler().runForEntity(player, () -> player.sendMessage(
                ChatColor.GREEN + "Your base Player profession is now level " + level + "!"));
        }
    }

    private void tick() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            buffer.merge(player.getUniqueId(), 1, Integer::sum);
        }
    }
}
