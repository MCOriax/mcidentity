package io.github.mcoriax.mcidentity.common;

import io.github.mcengine.mclibs.api.log.LogEntry;
import io.github.mcengine.mclibs.common.log.PluginLog;
import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Checks which changes of an identity reach the log. */
class IdentityLogEntriesTest {

    private static final UUID PLAYER = new UUID(0, 1);

    private final List<String> written = new ArrayList<>();
    private final IMCIdentityDB storage = PluginLog.to(this::write)
        .observe(IMCIdentityDB.class, fake(), new IdentityLogEntries()::describe);
    private Object answer;

    @Test
    void changesAreWrittenAndReadsAreNot() {
        storage.addStat(PLAYER, "strength", 2);
        storage.updateStats(PLAYER, PlayerStatsRecord.starting());
        answer = Optional.empty();
        storage.changeStats(PLAYER, Map.of("luck", 1));
        storage.getStats(PLAYER);

        assertEquals(String.join("\n",
            "stats.changed {strength=2, result=done}",
            "stats.set {stat_points=0, health=20, food=20, energy=100, strength=0, defense=0, wisdom=0, luck=0, agility=0,"
                + " resilience=0, result=done}",
            "stats.changed {luck=1, result=refused}"), String.join("\n", written));
    }

    /** A storage that answers every call with {@link #answer}. */
    private IMCIdentityDB fake() {
        return (IMCIdentityDB) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{IMCIdentityDB.class},
            (proxy, method, arguments) -> CompletableFuture.completedFuture(answer));
    }

    private void write(LogEntry entry) {
        assertEquals(PLAYER, entry.playerId());
        written.add(entry.type() + " " + entry.attributes());
    }
}
