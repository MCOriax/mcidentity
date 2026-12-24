package io.github.mcoriax.mcidentity.common;

import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.UnaryOperator;

/**
 * The RAM cache of the profession every online player wears, with its progress
 * and the player's stats.
 *
 * <p>Internal: {@link MCIdentityProvider} owns the one instance and is the way in.</p>
 *
 * <p>Sessions are immutable records, so every mutation replaces the whole entry
 * through {@link ConcurrentHashMap#computeIfPresent}. That keeps a read on the
 * main thread from ever observing a half-applied update written by an
 * asynchronous database callback.</p>
 */
final class SessionCache {

    /**
     * The session each online player currently holds, keyed by player UUID.
     */
    private final Map<UUID, ActiveProfessionSession> sessions = new ConcurrentHashMap<>();

    /**
     * Adds or replaces a player's session.
     * @param session The session to store.
     */
    void put(ActiveProfessionSession session) {
        sessions.put(session.playerUuid(), session);
    }

    /**
     * Drops a player's session.
     * @param playerUuid The UUID of the player.
     */
    void remove(UUID playerUuid) {
        sessions.remove(playerUuid);
    }

    /**
     * Reads a player's session.
     * @param playerUuid The UUID of the player.
     * @return The session, or empty when the player has none cached.
     */
    Optional<ActiveProfessionSession> get(UUID playerUuid) {
        return Optional.ofNullable(sessions.get(playerUuid));
    }

    /**
     * Atomically derives a new session from the cached one, doing nothing when
     * the player has no session cached.
     * @param playerUuid The UUID of the player.
     * @param change Produces the replacement from the current session.
     */
    void update(UUID playerUuid, UnaryOperator<ActiveProfessionSession> change) {
        sessions.computeIfPresent(playerUuid, (uuid, session) -> change.apply(session));
    }
}
