package io.github.mcoriax.mcidentity.api.effect;

import java.util.UUID;

/**
 * Something that runs while a player wears a profession that names it.
 *
 * <p>Every call runs on the thread that owns the player, so an effect may use
 * the server API for that player directly, also on Folia. An exception is
 * logged with the effect's id and stops nothing else.</p>
 */
public interface ProfessionEffect {

    /**
     * Names the effect, the way a profession refers to it. Letter case does not count.
     * @return The id, such as {@code myplugin_night_vision}.
     */
    String id();

    /**
     * Starts the effect: on join, when the profession is put on, and again
     * after a respawn. {@link #onRemove} always runs between two starts.
     * @param playerUuid The player's UUID.
     * @param level The level of the profession.
     */
    void onWear(UUID playerUuid, int level);

    /**
     * Tells a running effect that the profession reached a new level. Runs once per level.
     * @param playerUuid The player's UUID.
     * @param level The new level.
     */
    default void onLevelChange(UUID playerUuid, int level) {
    }

    /**
     * Ends the effect: on quit, when the profession is taken off or swapped,
     * before the restart after a respawn, and when MCIdentity stops.
     * @param playerUuid The player's UUID.
     */
    void onRemove(UUID playerUuid);
}
