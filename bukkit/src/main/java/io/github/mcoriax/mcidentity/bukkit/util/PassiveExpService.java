package io.github.mcoriax.mcidentity.bukkit.util;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformTask;
import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.common.BaseProfession;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Grants passive playtime EXP to the player's base {@code player} profession.
 *
 * <p>One EXP accrues per online second, whichever profession is worn, and the
 * base profession levels at {@link BaseProfession#EXP_PER_LEVEL} EXP per level,
 * without a cap.</p>
 *
 * <p>The EXP is buffered here and handed to the provider every five minutes,
 * when a player quits, and when the plugin disables. The provider stores it
 * and keeps what storage refused for the next round.</p>
 */
public final class PassiveExpService {

    private static final long TICK_PERIOD_MILLIS = 1_000L;
    private static final long FLUSH_PERIOD_MILLIS = 5 * 60 * 1_000L;

    private final MCIdentityLifecycle lifecycle;

    /** EXP earned and not handed over yet, by player UUID. */
    private final Map<UUID, Integer> buffer = new ConcurrentHashMap<>();

    private PlatformTask tickTask;
    private PlatformTask flushTask;

    /**
     * Creates the service, without starting it.
     * @param lifecycle The services of the running plugin.
     */
    public PassiveExpService(MCIdentityLifecycle lifecycle) {
        this.lifecycle = lifecycle;
    }

    /** Starts the EXP tick and the periodic bulk write. */
    public void start() {
        tickTask = lifecycle.scheduler().runAsyncTimer(this::tick, TICK_PERIOD_MILLIS, TICK_PERIOD_MILLIS);
        flushTask = lifecycle.scheduler().runAsyncTimer(() -> {
            lifecycle.provider().retryExp();
            flushAll();
        }, FLUSH_PERIOD_MILLIS, FLUSH_PERIOD_MILLIS);
    }

    /** Stops the tasks and hands over everything buffered. The provider waits for the writes when it shuts down. */
    public void stop() {
        tickTask.cancel();
        flushTask.cancel();
        flushAll();
    }

    /**
     * Hands over the buffered EXP of one player.
     * @param playerUuid The player's UUID.
     */
    public void flush(UUID playerUuid) {
        Integer pending = buffer.remove(playerUuid);
        if (pending != null) {
            lifecycle.provider().addExp(playerUuid, BaseProfession.CODE, pending);
        }
    }

    private void flushAll() {
        buffer.keySet().forEach(this::flush);
    }

    private void tick() {
        for (Player player : Bukkit.getOnlinePlayers()) {
            buffer.merge(player.getUniqueId(), 1, Integer::sum);
        }
    }
}
