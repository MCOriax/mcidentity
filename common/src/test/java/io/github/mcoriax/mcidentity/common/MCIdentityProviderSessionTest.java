package io.github.mcoriax.mcidentity.common;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.never;
import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.github.mcoriax.mcidentity.api.model.IdentitySession;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.UnaryOperator;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Session loading tests for {@link MCIdentityProvider}.
 */
class MCIdentityProviderSessionTest extends ProviderTestSupport {

    private final PlayerStatsRecord stats = new PlayerStatsRecord(3, 100, 40, 20, 1, 2, 3, 4, 5, 6);

    @Test
    @DisplayName("loadSession caches the stats and starts with full current values")
    void testLoadSession() {
        when(mockDatabase.getWornKey(playerId))
            .thenReturn(CompletableFuture.completedFuture(Optional.of(UUID.randomUUID())));
        when(mockDatabase.getStats(playerId)).thenReturn(CompletableFuture.completedFuture(Optional.of(stats)));

        IdentitySession session = provider.loadSession(playerId, UnaryOperator.identity()).join().orElseThrow();

        assertEquals(40.0, session.currentHealth());
        assertEquals(stats, session.stats());
    }

    @Test
    @DisplayName("loadSession caches nothing when the stats row is missing")
    void testLoadSessionWithoutStats() {
        when(mockDatabase.getWornKey(playerId))
            .thenReturn(CompletableFuture.completedFuture(Optional.of(UUID.randomUUID())));
        when(mockDatabase.getStats(playerId)).thenReturn(CompletableFuture.completedFuture(Optional.empty()));

        assertTrue(provider.loadSession(playerId, UnaryOperator.identity()).join().isEmpty());
        assertTrue(provider.getSession(playerId).isEmpty());
    }

    @Test
    @DisplayName("A player without a key is loaded but has no session, and a second key is refused")
    void keylessPlayerAndSecondKey() {
        when(mockDatabase.getWornKey(playerId)).thenReturn(CompletableFuture.completedFuture(Optional.empty()));
        assertTrue(provider.loadSession(playerId, session -> session).join().isEmpty());
        assertTrue(provider.isLoaded(playerId));
        assertTrue(provider.getSession(playerId).isEmpty());

        when(mockDatabase.getWornKey(playerId))
            .thenReturn(CompletableFuture.completedFuture(Optional.of(UUID.randomUUID())));
        assertFalse(provider.wearKey(playerId, UUID.randomUUID(), session -> session).join());
        verify(mockDatabase, never()).wearKey(any(), any());
    }
}
