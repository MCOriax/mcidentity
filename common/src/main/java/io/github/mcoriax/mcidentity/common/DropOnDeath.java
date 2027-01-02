package io.github.mcoriax.mcidentity.common;

import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;

import java.util.concurrent.CompletableFuture;

/** The switch, kept in RAM too: a death has to answer at once. Another server's change arrives at a refresh. */
final class DropOnDeath {

    private final IMCIdentityDB database;
    private volatile boolean enabled;

    DropOnDeath(IMCIdentityDB database) {
        this.database = database;
    }

    boolean isEnabled() {
        return enabled;
    }

    CompletableFuture<Void> set(boolean value) {
        return database.setDropOnDeath(value).thenRun(() -> enabled = value);
    }

    CompletableFuture<Void> refresh() {
        return database.getDropOnDeath().thenAccept(value -> enabled = value);
    }
}
