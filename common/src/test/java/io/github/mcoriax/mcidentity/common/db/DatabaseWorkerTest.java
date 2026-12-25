package io.github.mcoriax.mcidentity.common.db;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.concurrent.CompletionException;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * What a failed operation does to the future the caller holds.
 */
class DatabaseWorkerTest {

    private final DatabaseWorker worker = new DatabaseWorker(1, "test", silent(), SQLException.class);

    private static Logger silent() {
        Logger logger = Logger.getAnonymousLogger();
        logger.setLevel(Level.OFF);
        return logger;
    }

    @AfterEach
    void tearDown() {
        worker.shutdown();
    }

    @Test
    void onlyAReadWithAFallbackHidesADriverFailure() {
        assertEquals("fallback", worker.read("fallback", () -> {
            throw new SQLException("down");
        }).join());
        assertThrows(CompletionException.class, () -> worker.readOrThrow(() -> {
            throw new SQLException("down");
        }).join());
        assertThrows(CompletionException.class, () -> worker.write(() -> {
            throw new SQLException("down");
        }).join());
    }

    @Test
    void writeOrThrowReachesTheCaller() {
        CompletionException failure = assertThrows(CompletionException.class, () -> worker.writeOrThrow(() -> {
            throw new SQLException("down");
        }, "No schema").join());
        assertInstanceOf(IllegalStateException.class, failure.getCause());
        assertEquals("No schema", failure.getCause().getMessage());
        assertInstanceOf(SQLException.class, failure.getCause().getCause());
    }

    @Test
    void shutdownWaitsForQueuedWrites() {
        AtomicInteger written = new AtomicInteger();
        for (int i = 0; i < 3; i++) {
            worker.write(() -> {
                Thread.sleep(50);
                written.incrementAndGet();
            });
        }
        worker.shutdown();
        assertEquals(3, written.get());
    }

    @Test
    void anUnexpectedFailureIsNeverHidden() {
        CompletionException failure = assertThrows(CompletionException.class, () -> worker.read("fallback", () -> {
            throw new IllegalArgumentException("bug");
        }).join());
        assertInstanceOf(IllegalArgumentException.class, failure.getCause());
    }
}
