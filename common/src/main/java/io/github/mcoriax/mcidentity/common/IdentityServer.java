package io.github.mcoriax.mcidentity.common;

import java.io.File;
import java.util.UUID;

/**
 * What {@link MCIdentityProvider} asks of the running server. The {@code bukkit}
 * module implements it, and every call is safe on any thread.
 */
public interface IdentityServer {

    /**
     * Registers every profession file of a folder.
     * @param folder The folder.
     */
    void registerProfessions(File folder);

    /**
     * Awards an online player the EXP their worn profession gives for an action.
     * @param playerUuid The player's UUID.
     * @param action The action key.
     */
    void awardExp(UUID playerUuid, String action);

    /**
     * Awards an online player the EXP their worn profession gives for an action on a target.
     * @param playerUuid The player's UUID.
     * @param action The action key.
     * @param targetType The target.
     */
    void awardExp(UUID playerUuid, String action, String targetType);

    /**
     * Adds EXP to the profession an online player wears.
     * @param playerUuid The player's UUID.
     * @param exp The EXP.
     */
    void awardExp(UUID playerUuid, int exp);

    /**
     * Shows a player the profession they now wear, and runs its effects.
     * @param playerUuid The player's UUID.
     */
    void professionChanged(UUID playerUuid);

    /**
     * Tells a player about new levels, and their effects when they wear the profession.
     * @param playerUuid The player's UUID.
     * @param professionCode The profession that gained them.
     * @param from The level before.
     * @param to The level now.
     */
    void levelChanged(UUID playerUuid, String professionCode, int from, int to);
}
