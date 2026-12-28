package io.github.mcoriax.mcidentity.common;

import io.github.mcengine.mclibs.common.log.LogContext;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

/**
 * Runs the storage calls of one player one after the other, in the order they
 * were asked for. Different players do not wait for each other.
 *
 * <p>Storage uses several threads, or HTTP, so two calls that overlap may end in
 * any order, and an older value could land on a newer one.</p>
 */
final class PlayerQueue {

    /** The last call of every player that still has work. */
    private final Map<UUID, CompletableFuture<?>> tails = new ConcurrentHashMap<>();

    /**
     * Runs a call once every earlier call of the player has ended, however it ended.
     * @param playerUuid The player's UUID.
     * @param call Starts the storage call.
     * @param <T> The result type.
     * @return The call's own outcome.
     */
    <T> CompletableFuture<T> run(UUID playerUuid, Supplier<CompletableFuture<T>> call) {
        CompletableFuture<T> result = new CompletableFuture<>();
        // The call may start in the thread of the one before it, and still belongs to who asked for it.
        LogContext now = LogContext.current();
        CompletableFuture<?> previous = tails.put(playerUuid, result);
        if (previous == null) {
            start(playerUuid, call, result);
        } else {
            previous.whenComplete((ignored, error) -> now.run(() -> start(playerUuid, call, result)));
        }
        return result;
    }

    private <T> void start(UUID playerUuid, Supplier<CompletableFuture<T>> call, CompletableFuture<T> result) {
        CompletableFuture<T> work;
        try {
            work = call.get();
        } catch (RuntimeException e) {
            work = CompletableFuture.failedFuture(e);
        }
        work.whenComplete((value, error) -> {
            tails.remove(playerUuid, result);
            if (error != null) {
                result.completeExceptionally(error);
            } else {
                result.complete(value);
            }
        });
    }

    /**
     * Reports when the queued calls are done.
     * @return A future that completes when every call queued now has ended. It never fails.
     */
    CompletableFuture<Void> drained() {
        if (tails.isEmpty()) {
            return CompletableFuture.completedFuture(null);
        }
        return CompletableFuture.allOf(tails.values().stream()
            .map(tail -> tail.handle((value, error) -> null))
            .toArray(CompletableFuture[]::new))
            // A call that ended may be about to start the next one, so look again a moment later.
            .thenComposeAsync(ended -> drained(), CompletableFuture.delayedExecutor(20, TimeUnit.MILLISECONDS));
    }
}
