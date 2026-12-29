package io.github.mcoriax.mcidentity.common;

import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Write-path tests for {@link MCIdentityProvider}: delegation, key lower-casing
 * and keeping the in-RAM session in sync after a successful database write.
 */
class MCIdentityProviderMutationTest extends ProviderTestSupport {

    private static PlayerStatsRecord stats(int statPoints) {
        return new PlayerStatsRecord(statPoints, 100, 20, 20, 0, 0, 0, 0, 0, 0);
    }

    @Test
    @DisplayName("addStat lowercases the stat key and delegates")
    void testAddStatLowercased() {
        when(mockDatabase.addStat(any(), anyString(), anyInt())).thenReturn(CompletableFuture.completedFuture(null));
        provider.addStat(playerId, "Energy", 5).join();
        verify(mockDatabase).addStat(playerId, "energy", 5);
    }

    @Test
    @DisplayName("addStat puts the stored stats into the session of an online player")
    void testAddStatRefreshesSession() {
        loadSession(stats(0));
        when(mockDatabase.addStat(any(), anyString(), anyInt())).thenReturn(CompletableFuture.completedFuture(null));
        when(mockDatabase.getStats(playerId)).thenReturn(CompletableFuture.completedFuture(Optional.of(stats(4))));

        provider.addStat(playerId, "strength", 1).join();

        assertEquals(4, provider.getSession(playerId).orElseThrow().stats().getStatPoints());
    }

    @Test
    @DisplayName("changeStats puts the stored result into the session, and a refused change changes nothing")
    void testChangeStats() {
        loadSession(stats(0));
        when(mockDatabase.changeStats(playerId, Map.of("stat_points", 7)))
            .thenReturn(CompletableFuture.completedFuture(Optional.of(stats(7))));
        when(mockDatabase.changeStats(playerId, Map.of("stat_points", -9)))
            .thenReturn(CompletableFuture.completedFuture(Optional.empty()));

        provider.changeStats(playerId, Map.of("stat_points", 7)).join();
        assertTrue(provider.changeStats(playerId, Map.of("stat_points", -9)).join().isEmpty());

        assertEquals(7, provider.getSession(playerId).orElseThrow().stats().getStatPoints());
    }

    @Test
    @DisplayName("updateStats delegates and syncs the cached session")
    void testUpdateStatsUpdatesRam() {
        loadSession(stats(0));
        PlayerStatsRecord newStats = stats(7);
        when(mockDatabase.updateStats(any(), any())).thenReturn(CompletableFuture.completedFuture(null));

        provider.updateStats(playerId, newStats).join();

        verify(mockDatabase).updateStats(playerId, newStats);
        assertSame(newStats, provider.getSession(playerId).orElseThrow().stats());
    }

    @Test
    @DisplayName("A write that storage refuses fails the future and leaves the session as stored")
    void testFailedUpdateKeepsRam() {
        loadSession(stats(1));
        when(mockDatabase.updateStats(any(), any()))
            .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("down")));

        assertTrue(provider.updateStats(playerId, stats(7)).isCompletedExceptionally());

        assertEquals(1, provider.getSession(playerId).orElseThrow().stats().getStatPoints());
    }
}
