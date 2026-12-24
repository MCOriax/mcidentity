package io.github.mcoriax.mcidentity.common;

import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;
import io.github.mcoriax.mcidentity.api.model.ProfessionDefinition;

import java.util.concurrent.CompletableFuture;

/**
 * Prepares storage: the schema, then every registered profession, one after another.
 *
 * <p>Internal: {@link MCIdentityProvider} owns the one instance and is the way in.</p>
 */
final class ProfessionStorage {

    private final IMCIdentityDB database;
    private final ProfessionRegistry professions;

    ProfessionStorage(IMCIdentityDB database, ProfessionRegistry professions) {
        this.database = database;
        this.professions = professions;
    }

    CompletableFuture<Void> initialize() {
        CompletableFuture<Void> chain = database.initializeSchema();
        for (ProfessionDefinition profession : professions.all()) {
            chain = chain.thenCompose(v -> database.createProfession(profession.code(), profession.displayName()));
        }
        return chain;
    }
}
