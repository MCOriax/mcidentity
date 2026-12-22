package io.github.mcoriax.mcidentity.bukkit.storage;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformTask;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StorageRetryTest {

    private final PlatformScheduler scheduler = mock(PlatformScheduler.class);
    private final PlatformTask ticker = mock(PlatformTask.class);
    private final List<CompletableFuture<Void>> attempts = new ArrayList<>();
    private final StorageRetry retry = new StorageRetry(scheduler, Logger.getAnonymousLogger(), "sqlite",
        "created the schema", () -> {
            attempts.add(new CompletableFuture<>());
            return attempts.getLast();
        });

    @BeforeEach
    void setUp() {
        when(scheduler.runAsyncTimer(any(), anyLong(), anyLong())).thenReturn(ticker);
    }

    private Runnable startAndGetTick() {
        retry.start();
        ArgumentCaptor<Runnable> tick = ArgumentCaptor.forClass(Runnable.class);
        verify(scheduler).runAsyncTimer(tick.capture(), anyLong(), anyLong());
        return tick.getValue();
    }

    @Test
    void repeatsAfterAFailureAndStopsAfterASuccess() {
        Runnable tick = startAndGetTick();
        attempts.getFirst().completeExceptionally(new IllegalStateException("connection refused"));
        assertFalse(retry.isInitialized());
        verify(ticker, never()).cancel();

        tick.run();
        attempts.getLast().complete(null);
        assertTrue(retry.isInitialized());
        verify(ticker).cancel();

        tick.run();
        assertEquals(2, attempts.size());
    }

    @Test
    void attemptsNeverOverlap() {
        Runnable tick = startAndGetTick();
        tick.run();
        assertEquals(1, attempts.size());
    }
}
