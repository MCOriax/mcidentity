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
     * Draws the action bar and the name of an online player again.
     * @param playerUuid The player's UUID.
     */
    void displayChanged(UUID playerUuid);
}
