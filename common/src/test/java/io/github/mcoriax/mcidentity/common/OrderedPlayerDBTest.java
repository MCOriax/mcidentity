package io.github.mcoriax.mcidentity.common;

import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** The order of one player's storage calls, over a backend whose first write is slow. */
class OrderedPlayerDBTest {

    private final IMCIdentityDB backend = mock(IMCIdentityDB.class);
    private final OrderedPlayerDB database = new OrderedPlayerDB(backend);
    private final UUID player = UUID.randomUUID();
    private final CompletableFuture<Void> slow = new CompletableFuture<>();

    @BeforeEach
    void firstWriteIsSlow() {
        when(backend.updateStats(any(), any())).thenReturn(CompletableFuture.completedFuture(null));
        when(backend.updateStats(player, points(1))).thenReturn(slow);
        when(backend.getStats(any())).thenReturn(CompletableFuture.completedFuture(Optional.empty()));
    }

    private static PlayerStatsRecord points(int points) {
        return new PlayerStatsRecord(points, 100, 20, 20, 0, 0, 0, 0, 0, 0);
    }

    @Test
    @DisplayName("Writes of one player run one after the other")
    void writesKeepTheirOrder() {
        database.updateStats(player, points(1));
        CompletableFuture<Void> second = database.updateStats(player, points(2));
        verify(backend, never()).updateStats(player, points(2));
        assertFalse(second.isDone());

        slow.complete(null);

        InOrder order = inOrder(backend);
        order.verify(backend).updateStats(player, points(1));
        order.verify(backend).updateStats(player, points(2));
        assertTrue(second.isDone());
    }

    @Test
    @DisplayName("Nothing comes between the calls of one turn")
    void aTurnIsNotInterrupted() {
        CompletableFuture<Void> turn = database.inOneTurn(player, db -> db.updateStats(player, points(1))
            .thenCompose(v -> db.updateStats(player, points(2))));
        database.updateStats(player, points(3));
        slow.complete(null);

        InOrder order = inOrder(backend);
        order.verify(backend).updateStats(player, points(2));
        order.verify(backend).updateStats(player, points(3));
        assertTrue(turn.isDone());
    }

    @Test
    @DisplayName("Closing also waits for a call that starts when another one ends")
    void shutdownWaitsForFollowUps() {
        database.updateStats(player, points(1))
            .thenRun(() -> database.updateStats(player, points(2)));
        slow.completeAsync(() -> null, CompletableFuture.delayedExecutor(50, java.util.concurrent.TimeUnit.MILLISECONDS));
        database.shutdown();
        InOrder order = inOrder(backend);
        order.verify(backend).updateStats(player, points(2));
        order.verify(backend).shutdown();
    }

    @Test
    @DisplayName("A read sees the writes made before it, and other players do not wait")
    void readsWaitForTheSamePlayer() {
        UUID other = UUID.randomUUID();
        database.updateStats(player, points(1));
        database.getStats(player);
        database.getStats(other);
        verify(backend, never()).getStats(player);
        verify(backend).getStats(other);
        slow.complete(null);
        verify(backend).getStats(player);
    }

    @Test
    @DisplayName("A failed write does not hold up the next one")
    void failureDoesNotBlock() {
        CompletableFuture<Void> first = database.updateStats(player, points(1));
        CompletableFuture<Void> second = database.updateStats(player, points(2));
        slow.completeExceptionally(new IllegalStateException("down"));
        assertTrue(first.isCompletedExceptionally());
        assertFalse(second.isCompletedExceptionally());
        verify(backend).updateStats(player, points(2));
    }

    @Test
    @DisplayName("Closing stores what still waits before the backend closes")
    void shutdownDrains() {
        database.updateStats(player, points(1));
        database.updateStats(player, points(2));
        slow.completeAsync(() -> null, CompletableFuture.delayedExecutor(50, java.util.concurrent.TimeUnit.MILLISECONDS));
        database.shutdown();
        InOrder order = inOrder(backend);
        order.verify(backend).updateStats(player, points(2));
        order.verify(backend).shutdown();
    }
}
