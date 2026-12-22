package io.github.mcoriax.mcidentity.common.db;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The daemon worker pool a storage backend runs its operations on, off every
 * game thread. MCIdentity's backends and its add-ons' backends share it.
 *
 * <p>A failure of the backend's own type is logged: the write then completes
 * normally and the read answers its fallback, so an unreachable database shows
 * empty data instead of breaking the caller. Any other failure fails the
 * returned future.</p>
 */
public final class DatabaseWorker {

    private static final long STOP_WAIT_SECONDS = 10L;

    private final ExecutorService executor;
    private final Logger logger;
    private final Class<? extends Exception> handled;

    /**
     * Creates the pool.
     * @param poolSize The number of threads. SQLite needs 1, so writes to its file never contend.
     * @param poolName The base name of the threads.
     * @param logger The backend's logger.
     * @param handled The failure type of the backend's driver.
     */
    public DatabaseWorker(int poolSize, String poolName, Logger logger, Class<? extends Exception> handled) {
        AtomicInteger counter = new AtomicInteger(1);
        this.executor = Executors.newFixedThreadPool(poolSize, runnable -> {
            Thread thread = new Thread(runnable, poolName + "-" + counter.getAndIncrement());
            thread.setDaemon(true);
            return thread;
        });
        this.logger = logger;
        this.handled = handled;
    }

    /**
     * Runs a write, logging a driver failure.
     * @param write The write.
     * @return A future that completes once the write has finished, even when the driver failed.
     */
    public CompletableFuture<Void> write(Task write) {
        return submit(null, asWork(write), "Database write failed");
    }

    /**
     * Runs a write whose driver failure must reach the caller.
     * @param write The write.
     * @param failureMessage The message of the {@link IllegalStateException} the future then fails with.
     * @return A future that fails when the write does.
     */
    public CompletableFuture<Void> writeOrThrow(Task write, String failureMessage) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                write.run();
                return null;
            } catch (Exception e) {
                if (handled.isInstance(e)) {
                    throw new IllegalStateException(failureMessage, e);
                }
                throw unchecked(e);
            }
        }, executor);
    }

    /**
     * Runs a read, logging a driver failure.
     * @param fallback The answer when the driver failed.
     * @param read The read.
     * @param <T> The result type.
     * @return A future with the result, or the fallback.
     */
    public <T> CompletableFuture<T> read(T fallback, Work<T> read) {
        return submit(fallback, read, "Database read failed");
    }

    /**
     * Stops accepting work and waits for the operations already queued. Without the wait
     * the last writes of a stopping server are lost: the threads are daemons, and the
     * caller closes the driver next.
     */
    public void shutdown() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(STOP_WAIT_SECONDS, TimeUnit.SECONDS)) {
                logger.warning("Storage closed before every write finished");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private <T> CompletableFuture<T> submit(T fallback, Work<T> work, String logMessage) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return work.get();
            } catch (Exception e) {
                if (!handled.isInstance(e)) {
                    throw unchecked(e);
                }
                logger.log(Level.WARNING, logMessage, e);
                return fallback;
            }
        }, executor);
    }

    private static Work<Void> asWork(Task task) {
        return () -> {
            task.run();
            return null;
        };
    }

    private static RuntimeException unchecked(Exception e) {
        return e instanceof RuntimeException runtime ? runtime : new CompletionException(e);
    }

    /** A storage operation without a result. */
    @FunctionalInterface
    public interface Task {
        /**
         * Runs the operation.
         * @throws Exception When it fails.
         */
        void run() throws Exception;
    }

    /**
     * A storage operation with a result.
     * @param <T> The result type.
     */
    @FunctionalInterface
    public interface Work<T> {
        /**
         * Runs the operation.
         * @return The result.
         * @throws Exception When it fails.
         */
        T get() throws Exception;
    }
}
