package io.github.mcoriax.mcidentity.bukkit.commands.utils;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;
import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;
import io.github.mcoriax.mcidentity.bukkit.MCIdentityPlugin;
import io.github.mcoriax.mcidentity.bukkit.event.MCIdentityStatAddEvent;
import io.github.mcoriax.mcidentity.common.MCIdentityManager;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import io.github.mcoriax.mcidentity.common.model.ProfessionProgressRecord;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.plugin.PluginManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Spending stat points, and the event other plugins can cancel it with.
 */
class UpdateIdentityStatsTest {

    private final UUID playerUuid = UUID.randomUUID();
    private final Player player = mock(Player.class);
    private final MCIdentityPlugin plugin = mock(MCIdentityPlugin.class);
    private final PluginManager pluginManager = mock(PluginManager.class);
    private final IMCIdentityDB database = mock(IMCIdentityDB.class);
    private MockedStatic<Bukkit> bukkit;

    @BeforeEach
    void setUp() {
        bukkit = mockStatic(Bukkit.class);
        bukkit.when(Bukkit::getPluginManager).thenReturn(pluginManager);
        bukkit.when(Bukkit::isPrimaryThread).thenReturn(true);
        when(plugin.scheduler()).thenReturn(mock(PlatformScheduler.class));
        when(player.getUniqueId()).thenReturn(playerUuid);
        when(database.updateStats(any(), any())).thenReturn(CompletableFuture.completedFuture(null));
        new MCIdentityProvider(database);
        MCIdentityManager.cacheSession(new ActiveProfessionSession(playerUuid, "miner",
            new ProfessionProgressRecord(1, 0), new PlayerStatsRecord(10, 100, 20, 20, 1, 0, 0, 0, 0, 0),
            20, 100, 20));
    }

    @AfterEach
    void tearDown() {
        bukkit.close();
        MCIdentityManager.clear();
        MCIdentityProvider.instance = null;
    }

    private PlayerStats stats() {
        return MCIdentityManager.getSession(playerUuid).orElseThrow().stats();
    }

    private void spend(String stat, int amount) {
        UpdateIdentityStats.execute(plugin, player, MCIdentityManager.getSession(playerUuid).orElseThrow(), stat, amount);
    }

    @Test
    void spendingPointsFiresTheEventAndRaisesTheStat() {
        spend("strength", 4);

        ArgumentCaptor<Event> fired = ArgumentCaptor.forClass(Event.class);
        verify(pluginManager).callEvent(fired.capture());
        MCIdentityStatAddEvent event = (MCIdentityStatAddEvent) fired.getValue();
        assertSame(player, event.getPlayer());
        assertEquals(playerUuid, event.getPlayerUuid());
        assertEquals("strength", event.getStatKey());
        assertEquals(4, event.getAmount());
        assertEquals(5, stats().getStrength());
        assertEquals(6, stats().getStatPoints());
        verify(database).updateStats(any(), any());
    }

    @Test
    void aCancelledEventChangesNothing() {
        doAnswer(call -> {
            ((MCIdentityStatAddEvent) call.getArgument(0)).setCancelled(true);
            return null;
        }).when(pluginManager).callEvent(any());

        spend("strength", 4);

        assertEquals(1, stats().getStrength());
        assertEquals(10, stats().getStatPoints());
        verify(database, never()).updateStats(any(), any());
    }

    @Test
    void anUnknownStatFiresNoEvent() {
        spend("charisma", 4);

        verify(pluginManager, never()).callEvent(any());
        assertEquals(10, stats().getStatPoints());
    }
}
