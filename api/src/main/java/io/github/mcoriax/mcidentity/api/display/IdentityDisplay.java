package io.github.mcoriax.mcidentity.api.display;

import java.util.Optional;
import java.util.UUID;

/**
 * What an extension shows about a player on the action bar and before their name. Register it with
 * {@code MCIdentityProvider#registerDisplay}. Both functions are called on any thread, about twice a
 * second for every online player, so answer from RAM. Texts may hold legacy colour codes.
 */
public interface IdentityDisplay {

    /**
     * Gets the part of the action bar this extension adds, before health, food and energy.
     * @param playerUuid The player's UUID.
     * @return The text, or empty to add nothing.
     */
    default Optional<String> actionBar(UUID playerUuid) {
        return Optional.empty();
    }

    /**
     * Gets the tag this extension puts before the player's name in chat and in the tab list.
     * @param playerUuid The player's UUID.
     * @return The tag without outer spaces, or empty to add nothing.
     */
    default Optional<String> namePrefix(UUID playerUuid) {
        return Optional.empty();
    }
}
