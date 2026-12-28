package io.github.mcoriax.mcidentity.common;

import io.github.mcengine.mclibs.api.log.LogEntry;
import io.github.mcengine.mclibs.common.log.PluginLog;
import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import io.github.mcoriax.mcidentity.common.model.ProfessionProgressRecord;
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
    private long now;
    private final IMCIdentityDB storage = PluginLog.to(this::write)
        .observe(IMCIdentityDB.class, fake(), new IdentityLogEntries(() -> now)::describe);
    private Object answer;

    @Test
    void changesAreWrittenAndReadsAreNot() {
        storage.setActiveProfession(PLAYER, "miner");
        storage.updateProgress(PLAYER, "miner", new ProfessionProgressRecord(3, 40));
        storage.addStat(PLAYER, "strength", 2);
        storage.updateStats(PLAYER, PlayerStatsRecord.starting());
        storage.getActiveProfession(PLAYER);
        answer = Optional.empty();
        storage.changeStats(PLAYER, Map.of("luck", 1));
        storage.getStats(PLAYER);

        assertEquals(String.join("\n",
            "profession.changed {profession=miner, result=done}",
            "progress.set {profession=miner, level=3, exp=40, result=done}",
            "stats.changed {strength=2, result=done}",
            "stats.set {stat_points=0, health=20, food=20, energy=100, strength=0, defense=0, wisdom=0, luck=0, agility=0,"
                + " resilience=0, result=done}",
            "stats.changed {luck=1, result=refused}"), String.join("\n", written));
    }

    @Test
    void expIsWrittenOnceAMinuteAndNothingOfItIsLost() {
        gain(1, 0, 1, 10);
        now = 30_000;
        gain(1, 10, 1, 20);
        now = 60_000;
        gain(1, 20, 1, 30);

        assertEquals(List.of(
            "exp.changed {profession=miner, level=1, exp=10, before=1 / 0, result=done}",
            "exp.changed {profession=miner, level=1, exp=30, before=1 / 10, result=done}"), written);
    }

    @Test
    void everyLevelIsWrittenAndALostRaceIsNot() {
        gain(1, 90, 2, 5);
        gain(2, 5, 3, 0);
        answer = false;
        storage.replaceProgress(PLAYER, "miner", Optional.empty(), new ProfessionProgressRecord(9, 0));

        assertEquals(List.of(
            "level.changed {profession=miner, level=2, exp=5, before=1, result=done}",
            "level.changed {profession=miner, level=3, exp=0, before=2, result=done}"), written);
    }

    private void gain(int level, int exp, int newLevel, int newExp) {
        answer = true;
        storage.replaceProgress(PLAYER, "miner", Optional.of(new ProfessionProgressRecord(level, exp)),
            new ProfessionProgressRecord(newLevel, newExp));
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
