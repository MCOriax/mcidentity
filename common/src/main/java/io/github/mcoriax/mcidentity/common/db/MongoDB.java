package io.github.mcoriax.mcidentity.common.db;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.MongoWriteException;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.FindOneAndUpdateOptions;
import com.mongodb.client.model.ReturnDocument;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;
import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;
import io.github.mcoriax.mcidentity.api.model.KeyCause;
import com.mongodb.client.model.Indexes;
import com.mongodb.client.model.IndexOptions;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

import static io.github.mcoriax.mcidentity.common.db.MongoDocuments.COLLECTION_OPTIONS;
import static io.github.mcoriax.mcidentity.common.db.MongoDocuments.COLLECTION_STATS;
import static io.github.mcoriax.mcidentity.common.db.MongoDocuments.DROP_ON_DEATH;
import static io.github.mcoriax.mcidentity.common.db.MongoDocuments.FIELD_ENABLED;
import static io.github.mcoriax.mcidentity.common.db.MongoDocuments.FIELD_ID;
import static io.github.mcoriax.mcidentity.common.db.MongoDocuments.FIELD_WORN_BY;

/**
 * MongoDB implementation of {@link IMCIdentityDB}.
 *
 * <p>Each identity key has one document in {@code identity_keys}, keyed by the key UUID. Every operation
 * runs asynchronously on a dedicated daemon executor.</p>
 *
 * <p>A failed call is logged and fails its future.</p>
 */
public class MongoDB implements IMCIdentityDB {

    /**
     * Logger for read and write failures.
     */
    private static final Logger LOGGER = Logger.getLogger(MongoDB.class.getName());

    /** How long an answer may take, so a connection that died cannot hold a worker thread for ever. */
    private static final int ANSWER_SECONDS = 30;

    /**
     * The client this backend opened, or null when the database was handed in.
     */
    private final MongoClient mongoClient;

    /**
     * The database holding every collection.
     */
    private final MongoDatabase database;

    /**
     * Runs every operation off the game thread.
     */
    private final DatabaseWorker worker = new DatabaseWorker(4, "MCIdentity-MongoDB", LOGGER, RuntimeException.class);

    /**
     * Connects to a MongoDB deployment.
     * @param uri The connection string.
     * @param dbName The database name.
     */
    public MongoDB(String uri, String dbName) {
        this.mongoClient = MongoClients.create(MongoClientSettings.builder()
            // Below the connection string, so an address may still set its own time.
            .applyToSocketSettings(socket -> socket.readTimeout(ANSWER_SECONDS, TimeUnit.SECONDS))
            .applyConnectionString(new ConnectionString(uri)).build());
        this.database = this.mongoClient.getDatabase(dbName);
    }

    /**
     * Uses an already opened database, for tests.
     * @param database The database.
     */
    protected MongoDB(MongoDatabase database) {
        this.mongoClient = null;
        this.database = database;
    }

    @Override
    public CompletableFuture<Void> initializeSchema() {
        // Holds a player to one key. Taking a key off removes the field, so the sparse index skips it.
        return worker.writeOrThrow(() -> database.getCollection(COLLECTION_STATS).createIndex(
            Indexes.ascending(FIELD_WORN_BY), new IndexOptions().unique(true).sparse(true)),
            "Failed to create the MongoDB index");
    }

    @Override
    public CompletableFuture<Void> createKey(UUID keyUuid, PlayerStats stats) {
        return worker.writeOrThrow(() -> database.getCollection(COLLECTION_STATS).insertOne(
            MongoDocuments.toStatsDocument(stats).append(FIELD_ID, keyUuid.toString())),
            "Failed to create the identity key in MongoDB");
    }

    @Override
    public CompletableFuture<Optional<UUID>> getWornKey(UUID playerUuid) {
        return worker.readOrThrow(() -> Optional.ofNullable(
                database.getCollection(COLLECTION_STATS).find(MongoDocuments.byPlayer(playerUuid)).first())
            .map(MongoDB::keyOf));
    }

    @Override
    public CompletableFuture<Boolean> wearKey(UUID playerUuid, UUID keyUuid) {
        return worker.readOrThrow(() -> database.getCollection(COLLECTION_STATS).updateOne(
            Filters.and(MongoDocuments.byKey(keyUuid), Filters.exists(FIELD_WORN_BY, false)),
            Updates.set(FIELD_WORN_BY, playerUuid.toString())).getModifiedCount() == 1);
    }

    @Override
    public CompletableFuture<Optional<UUID>> unwearKey(UUID playerUuid, KeyCause cause) {
        return worker.readOrThrow(() -> Optional.ofNullable(database.getCollection(COLLECTION_STATS)
                .findOneAndUpdate(MongoDocuments.byPlayer(playerUuid), Updates.unset(FIELD_WORN_BY)))
            .map(MongoDB::keyOf));
    }

    private static UUID keyOf(Document doc) {
        return UUID.fromString(doc.getString(FIELD_ID));
    }

    @Override
    public CompletableFuture<Boolean> getDropOnDeath() {
        return worker.readOrThrow(() -> {
            Document doc = database.getCollection(COLLECTION_OPTIONS).find(Filters.eq(FIELD_ID, DROP_ON_DEATH)).first();
            return doc != null && doc.getBoolean(FIELD_ENABLED, false);
        });
    }

    @Override
    public CompletableFuture<Void> setDropOnDeath(boolean enabled) {
        return worker.writeOrThrow(() -> database.getCollection(COLLECTION_OPTIONS).updateOne(
            Filters.eq(FIELD_ID, DROP_ON_DEATH), Updates.set(FIELD_ENABLED, enabled),
            new UpdateOptions().upsert(true)), "Failed to save drop_on_death in MongoDB");
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Optional<PlayerStats>> changeStats(UUID playerUuid, Map<String, Integer> changes) {
        StatKeys.requireChangeable(changes.keySet());
        List<Bson> conditions = new ArrayList<>(List.of(MongoDocuments.byPlayer(playerUuid)));
        List<Bson> amounts = new ArrayList<>();
        changes.forEach((key, amount) -> {
            conditions.add(Filters.gte(key, -(long) amount));
            amounts.add(Updates.inc(key, amount));
        });
        return worker.readOrThrow(() -> Optional.ofNullable(database.getCollection(COLLECTION_STATS).findOneAndUpdate(
                Filters.and(conditions), Updates.combine(amounts),
                new FindOneAndUpdateOptions().returnDocument(ReturnDocument.AFTER)))
            .map(MongoDocuments::readStats));
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Optional<PlayerStats>> getStats(UUID playerUuid) {
        return worker.readOrThrow(() -> {
            Document doc = database.getCollection(COLLECTION_STATS).find(MongoDocuments.byPlayer(playerUuid)).first();
            return doc == null ? Optional.empty() : Optional.of(MongoDocuments.readStats(doc));
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Integer> getStat(UUID playerUuid, String statKey) {
        if (!StatKeys.isValid(statKey)) {
            return CompletableFuture.completedFuture(0);
        }
        return worker.readOrThrow(() -> {
            Document doc = database.getCollection(COLLECTION_STATS).find(MongoDocuments.byPlayer(playerUuid)).first();
            return doc == null ? 0 : doc.getInteger(statKey, 0);
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> updateStats(UUID playerUuid, PlayerStats stats) {
        return worker.write(() -> database.getCollection(COLLECTION_STATS).updateOne(
            MongoDocuments.byPlayer(playerUuid),
            new Document("$set", MongoDocuments.toStatsDocument(stats))));
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> addStat(UUID playerUuid, String statKey, int amount) {
        if (!StatKeys.isValid(statKey)) {
            return CompletableFuture.completedFuture(null);
        }
        return worker.write(() -> database.getCollection(COLLECTION_STATS).updateOne(
            MongoDocuments.byPlayer(playerUuid), Updates.inc(statKey, amount)));
    }

    /** {@inheritDoc} */
    @Override
    public void shutdown() {
        worker.shutdown();
        if (mongoClient != null) {
            mongoClient.close();
        }
    }
}
