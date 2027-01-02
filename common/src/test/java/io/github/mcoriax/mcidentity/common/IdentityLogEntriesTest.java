package io.github.mcoriax.mcidentity.common;

import io.github.mcengine.mclibs.api.log.LogEntry;
import io.github.mcengine.mclibs.common.log.PluginLog;
import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;
import io.github.mcoriax.mcidentity.api.model.KeyCause;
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
        UUID key = new UUID(0, 2);
        answer = true;
        storage.wearKey(PLAYER, key);
        answer = Optional.of(key);
        storage.unwearKey(PLAYER, KeyCause.DEATH);
        answer = Optional.empty();
        storage.unwearKey(PLAYER, KeyCause.COMMAND);

        assertEquals(String.join("\n",
            "stats.changed {strength=2, result=done}",
            "stats.set {stat_points=0, health=20, food=20, energy=100, strength=0, defense=0, wisdom=0, luck=0, agility=0,"
                + " resilience=0, result=done}",
            "stats.changed {luck=1, result=refused}",
            "key.worn {key=00000000-0000-0000-0000-000000000002, result=done}",
            "key.unworn {key=00000000-0000-0000-0000-000000000002, cause=death, result=done}"), String.join("\n", written));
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
