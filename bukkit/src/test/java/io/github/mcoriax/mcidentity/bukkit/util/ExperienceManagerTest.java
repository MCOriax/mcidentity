package io.github.mcoriax.mcidentity.bukkit.util;

import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;
import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentity.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentity.common.BaseProfession;
import io.github.mcoriax.mcidentity.common.MCIdentityManager;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import io.github.mcoriax.mcidentity.common.model.ProfessionProgressRecord;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * The reward lookup and the level-up math, over a mocked storage backend.
 */
class ExperienceManagerTest {

    private static final String MINER = "miner";
    private static final int MAX_LEVEL = 10;
    private static final int EXP_UP = 100;

    private final UUID playerUuid = UUID.randomUUID();
    private final IMCIdentityDB database = mock(IMCIdentityDB.class);
    private final PlatformScheduler scheduler = mock(PlatformScheduler.class);
    private final Player player = mock(Player.class);
    private ExperienceManager experience;

    @BeforeEach
    void setUp() {
        when(database.updateProgress(any(), anyString(), any())).thenReturn(CompletableFuture.completedFuture(null));
        when(database.updateStats(any(), any())).thenReturn(CompletableFuture.completedFuture(null));
        new MCIdentityProvider(database);
        when(player.getUniqueId()).thenReturn(playerUuid);

        JavaPlugin plugin = mock(JavaPlugin.class);
        when(plugin.getLogger()).thenReturn(Logger.getAnonymousLogger());
        Schedulers.set(scheduler);
        experience = new ExperienceManager(plugin);

        MCIdentityManager.setProfessionLevelConfig(MINER, MAX_LEVEL, EXP_UP);
        MCIdentityManager.setProfessionExpConfig(MINER, Map.of(
            "jump", "5",
            "broken", "lots",
            "ranged", "3~7",
            "kill_mob", Map.of("zombie", "20"),
            "deal_damage", Map.of("1~10", "2", "11-20", "4", "50", "9")));
    }

    @AfterEach
    void tearDown() {
        MCIdentityManager.clear();
        MCIdentityProvider.instance = null;
    }

    private void wearing(int level, int exp) {
        MCIdentityManager.cacheSession(new ActiveProfessionSession(playerUuid, MINER,
            new ProfessionProgressRecord(level, exp), new PlayerStatsRecord(1, 100, 20, 20, 0, 0, 0, 0, 0, 0),
            20, 100, 20));
    }

    private void assertProgress(int level, int exp) {
        ActiveProfessionSession session = MCIdentityManager.getSession(playerUuid).orElseThrow();
        assertEquals(level, session.progress().getLevel(), "level");
        assertEquals(exp, session.progress().getExp(), "exp");
    }

    private int statPoints() {
        return MCIdentityManager.getSession(playerUuid).orElseThrow().stats().getStatPoints();
    }

    @Test
    void plainActionAddsItsReward() {
        wearing(1, 0);

        experience.awardExp(player, "jump");
        experience.awardExp(player, "jump", "anything");
        experience.awardExp(player, "jump", 3.0);

        assertProgress(1, 15);
        verify(database, times(3)).updateProgress(any(), anyString(), any());
    }

    @Test
    void targetPicksItsOwnReward() {
        wearing(1, 0);

        experience.awardExp(player, "kill_mob", "ZOMBIE");
        experience.awardExp(player, "kill_mob", "cow");
        // A nested action has no reward without a target.
        experience.awardExp(player, "kill_mob");

        assertProgress(1, 20);
    }

    @Test
    void amountPicksTheRangeThatHoldsIt() {
        wearing(1, 0);

        experience.awardExp(player, "deal_damage", 10.0);
        experience.awardExp(player, "deal_damage", 11.0);
        experience.awardExp(player, "deal_damage", 50.0);
        experience.awardExp(player, "deal_damage", 10.5);

        assertProgress(1, 15);
    }

    @Test
    void rangedRewardStaysInsideItsRange() {
        for (int i = 0; i < 50; i++) {
            wearing(1, 0);
            experience.awardExp(player, "ranged");
            int exp = MCIdentityManager.getSession(playerUuid).orElseThrow().progress().getExp();
            assertTrue(exp >= 3 && exp <= 7, "reward " + exp);
        }
    }

    @Test
    void unknownActionInvalidRewardAndMissingSessionAwardNothing() {
        experience.awardExp(player, "jump");
        wearing(1, 0);
        experience.awardExp(player, "unknown");
        experience.awardExp(player, "broken");

        assertProgress(1, 0);
        verify(database, never()).updateProgress(any(), anyString(), any());
    }

    @Test
    void levelUpKeepsTheRemainderAndGrantsStatPoints() {
        wearing(1, 95);

        experience.calculateExpAndLevel(player, MCIdentityManager.getSession(playerUuid).orElseThrow(), 210);

        assertProgress(4, 5);
        int perLevel = (statPoints() - 1) / 3;
        assertEquals(BaseProfession.STAT_POINTS_PER_LEVEL, perLevel);
        verify(scheduler, times(3)).runForEntity(any(), any(), any());
        verify(database).updateStats(any(), any());
    }

    @Test
    void theCapStopsLevelsAndDropsLeftoverExp() {
        wearing(MAX_LEVEL - 1, 0);
        experience.calculateExpAndLevel(player, MCIdentityManager.getSession(playerUuid).orElseThrow(), 1000);
        assertProgress(MAX_LEVEL, 0);
        int points = statPoints();

        experience.calculateExpAndLevel(player, MCIdentityManager.getSession(playerUuid).orElseThrow(), 1000);
        assertProgress(MAX_LEVEL, 0);
        assertEquals(points, statPoints());
    }
}
