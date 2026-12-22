package io.github.mcoriax.mcidentity.bukkit.storage;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformTask;
import io.github.mcengine.mclibs.common.text.ErrorText;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
import java.util.logging.Logger;

/**
 * Repeats a plugin's storage start-up every ten seconds until it succeeds, so a
 * database or central server that is still starting only delays the plugin.
 * MCIdentity and its add-ons share it.
 */
public final class StorageRetry {

    private static final long PERIOD_MILLIS = 10_000L;

    private final PlatformScheduler scheduler;
    private final Logger logger;
    private final String type;
    private final String outcome;
    private final Supplier<? extends CompletableFuture<?>> initialization;

    /** Set while an attempt waits for the database, so attempts never overlap. */
    private final AtomicBoolean attempting = new AtomicBoolean();
    private volatile boolean initialized;
    private volatile PlatformTask ticker;

    /**
     * Creates the start-up, without running it.
     * @param scheduler The plugin's scheduler.
     * @param logger The plugin's logger.
     * @param type The configured {@code database.type}, for the log.
     * @param outcome What a successful start-up did, for the log, such as {@code created the rune schema}.
     * @param initialization Starts one attempt.
     */
    public StorageRetry(PlatformScheduler scheduler, Logger logger, String type, String outcome,
                        Supplier<? extends CompletableFuture<?>> initialization) {
        this.scheduler = scheduler;
        this.logger = logger;
        this.type = type;
        this.outcome = outcome;
        this.initialization = initialization;
    }

    /** Runs the first attempt now and repeats it until one succeeds. */
    public void start() {
        ticker = scheduler.runAsyncTimer(this::attempt, PERIOD_MILLIS, PERIOD_MILLIS);
        attempt();
    }

    /** {@return whether an attempt has succeeded} */
    public boolean isInitialized() {
        return initialized;
    }

    /** Stops repeating. */
    public void stop() {
        PlatformTask task = ticker;
        if (task != null) {
            task.cancel();
            ticker = null;
        }
    }

    private void attempt() {
        if (initialized || !attempting.compareAndSet(false, true)) {
            return;
        }
        initialization.get().whenComplete((ignored, error) -> {
            if (error == null) {
                initialized = true;
                stop();
                logger.info("Connected to " + type + " storage and " + outcome);
            } else {
                logger.warning("Failed to initialize the " + type + " storage: " + ErrorText.of(error)
                    + ". Retrying in 10 seconds...");
            }
            attempting.set(false);
        });
    }
}
