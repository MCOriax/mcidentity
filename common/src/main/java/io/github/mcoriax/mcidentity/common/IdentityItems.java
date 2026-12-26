package io.github.mcoriax.mcidentity.common;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.api.account.AccountInventories;
import io.github.mcoriax.mcidentity.api.model.IdentityStorage;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The inventory and the ender chest of each identity. MCMultiverse or MCRealm keeps them, under an account of the
 * identity that has the UUID of its player, so MCIdentity stores no item.
 */
final class IdentityItems {

    private static final String ACCOUNT_TYPE = "identity";

    private final IdentityServer server;

    IdentityItems(IdentityServer server) {
        this.server = server;
    }

    CompletableFuture<Boolean> open(UUID playerUuid, IdentityStorage storage, int page) {
        if (!server.isStorageEnabled(storage)) {
            return refuse("An identity has no " + storage.key() + " on this server.");
        }
        AccountInventories inventories = server.accountInventories().orElse(null);
        if (inventories == null) {
            return refuse("The " + storage.key() + " of an identity needs MCMultiverse or MCRealm.");
        }
        Account identity = new Account(ACCOUNT_TYPE, playerUuid);
        return switch (storage) {
            case INVENTORY -> inventories.openInventory(playerUuid, identity, page);
            case ENDERCHEST -> inventories.openEnderChest(playerUuid, identity, page);
        };
    }

    private static CompletableFuture<Boolean> refuse(String reason) {
        return CompletableFuture.failedFuture(new IllegalStateException(reason));
    }
}
