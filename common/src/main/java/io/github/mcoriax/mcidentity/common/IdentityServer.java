package io.github.mcoriax.mcidentity.common;

import io.github.mcengine.mclibs.api.account.AccountInventories;
import io.github.mcoriax.mcidentity.api.model.IdentityStorage;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * What {@link MCIdentityProvider} asks of the running server. The {@code bukkit}
 * module implements it, and every call is safe on any thread.
 */
public interface IdentityServer {

    /**
     * Registers professions as they are written in the settings.
     * @param professions The content of each profession by its key.
     */
    void registerProfessions(Map<String, ?> professions);

    /**
     * Finds what keeps the items of accounts.
     * @return MCMultiverse or MCRealm, whichever runs; empty when neither does.
     */
    Optional<AccountInventories> accountInventories();

    /**
     * Reports whether identities have a storage.
     * @param storage The storage.
     * @return true when it is switched on.
     */
    boolean isStorageEnabled(IdentityStorage storage);

    /**
     * Switches a storage on or off for every identity, and saves it.
     * @param storage The storage.
     * @param enabled Whether identities have it.
     * @return Completes when it is saved.
     */
    CompletableFuture<Void> setStorageEnabled(IdentityStorage storage, boolean enabled);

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
