package io.github.mcoriax.mcidentity.tools;

import io.github.mcengine.mclibs.api.agent.ToolCaller;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

/**
 * The shared fail closed caller check of the identity tools.
 */
final class PlayerToolSupport {

    /**
     * The answer given to any caller that is not an online player.
     */
    static final String NOT_A_PLAYER = "Error: This tool is only available to an in-game player.";

    /**
     * The answer given when the player's identity is not loaded.
     */
    static final String NO_IDENTITY = "Your identity is not loaded yet.";

    /**
     * The answer given when the identity could not be read.
     */
    static final String READ_FAILED = "Error: Your identity could not be read right now. Please try again shortly.";

    /**
     * Prevents instantiation: this class holds static helpers only.
     */
    private PlayerToolSupport() {
    }

    /**
     * Resolves the caller to an online player and formats that player's own
     * stats. The caller's UUID is the only one ever read, so a tool
     * built on this can never report another player's data.
     *
     * @param port The server port.
     * @param caller The account the tool runs for.
     * @param format Turns the snapshot into the answer.
     * @return A future holding the answer; it never completes exceptionally.
     */
    static CompletableFuture<String> withOwnIdentity(IdentityToolPort port, ToolCaller caller,
                                                     Function<IdentitySnapshot, String> format) {
        Optional<UUID> playerUuid = caller == null ? Optional.empty() : caller.playerUuid();
        if (playerUuid.isEmpty()) {
            return CompletableFuture.completedFuture(NOT_A_PLAYER);
        }
        UUID uuid = playerUuid.get();
        return port.isOnlinePlayer(uuid)
            .thenCompose(online -> Boolean.TRUE.equals(online)
                ? port.activeIdentity(uuid).thenApply(identity -> identity.map(format).orElse(NO_IDENTITY))
                : CompletableFuture.completedFuture(NOT_A_PLAYER))
            .exceptionally(ex -> READ_FAILED);
    }

    /**
     * Formats a live value without a trailing {@code .0}.
     * @param value The value.
     * @return The formatted value.
     */
    static String formatValue(double value) {
        if (value == Math.rint(value) && !Double.isInfinite(value)) {
            return String.valueOf((long) value);
        }
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
