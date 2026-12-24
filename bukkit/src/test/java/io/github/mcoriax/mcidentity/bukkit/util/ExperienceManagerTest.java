package io.github.mcoriax.mcidentity.bukkit.util;

import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;
import io.github.mcoriax.mcidentity.api.effect.ProfessionEffect;
import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentity.api.model.ProfessionDefinition;
import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.bukkit.TestIdentity;
import io.github.mcoriax.mcidentity.common.BaseProfession;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryView;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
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
    private final TestIdentity identity = new TestIdentity();
    private final IMCIdentityDB database = identity.database;
    private final PlatformScheduler scheduler = mock(PlatformScheduler.class);
    private final Player player = mock(Player.class);
    private final ProfessionEffect probe = mock(ProfessionEffect.class);
    private ExperienceManager experience;

    @BeforeEach
    void setUp() {
        when(probe.id()).thenReturn("probe");
        when(player.getUniqueId()).thenReturn(playerUuid);

        MCIdentityLifecycle lifecycle = mock(MCIdentityLifecycle.class);
        JavaPlugin plugin = mock(JavaPlugin.class);
        when(lifecycle.plugin()).thenReturn(plugin);
        when(plugin.getLogger()).thenReturn(Logger.getAnonymousLogger());
        when(lifecycle.scheduler()).thenReturn(scheduler);
        when(lifecycle.provider()).thenReturn(identity.provider);
        experience = new ExperienceManager(lifecycle);

        identity.provider.registerProfession(ProfessionDefinition.builder(MINER).levels(MAX_LEVEL, EXP_UP)
            .expAction("jump", "5")
            .expAction("broken", "lots")
            .expAction("ranged", "3~7")
            .expAction("kill_mob", Map.of("zombie", "20"))
            .expAction("deal_damage", Map.of("1~10", "2", "11-20", "4", "50", "9"))
            .effect("probe").build());
        identity.provider.registerEffect(probe);
    }

    private void wearing(int level, int exp) {
        identity.join(playerUuid, MINER, level, exp, new PlayerStatsRecord(1, 100, 20, 20, 0, 0, 0, 0, 0, 0));
    }

    private void assertProgress(int level, int exp) {
        ActiveProfessionSession session = identity.provider.getSession(playerUuid).orElseThrow();
        assertEquals(level, session.progress().getLevel(), "level");
        assertEquals(exp, session.progress().getExp(), "exp");
    }

    private int statPoints() {
        return identity.provider.getSession(playerUuid).orElseThrow().stats().getStatPoints();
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
            int exp = identity.provider.getSession(playerUuid).orElseThrow().progress().getExp();
            assertTrue(exp >= 3 && exp <= 7, "reward " + exp);
        }
    }

    @Test
    void aDirectAmountNeedsNoAction() {
        experience.awardExp(player, 5);
        wearing(1, 0);
        experience.awardExp(player, 30);
        experience.awardExp(player, -30);
        assertProgress(1, 30);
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
        doAnswer(call -> {
            call.<Runnable>getArgument(1).run();
            return null;
        }).when(scheduler).runForEntity(any(), any());
        when(player.getOpenInventory()).thenReturn(mock(InventoryView.class));
        wearing(1, 95);
        identity.provider.startEffects(playerUuid);

        experience.calculateExpAndLevel(player, identity.provider.getSession(playerUuid).orElseThrow(), 210);

        assertProgress(4, 5);
        int perLevel = (statPoints() - 1) / 3;
        assertEquals(BaseProfession.STAT_POINTS_PER_LEVEL, perLevel);
        verify(scheduler, times(3)).runForEntity(any(), any());
        verify(probe).onLevelChange(playerUuid, 4);
        verify(database).updateStats(any(), any());
    }

    @Test
    void theCapStopsLevelsAndDropsLeftoverExp() {
        wearing(MAX_LEVEL - 1, 0);
        experience.calculateExpAndLevel(player, identity.provider.getSession(playerUuid).orElseThrow(), 1000);
        assertProgress(MAX_LEVEL, 0);
        int points = statPoints();

        experience.calculateExpAndLevel(player, identity.provider.getSession(playerUuid).orElseThrow(), 1000);
        assertProgress(MAX_LEVEL, 0);
        assertEquals(points, statPoints());
    }
}
