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

import static io.github.mcoriax.mcidentity.common.db.MongoDocuments.COLLECTION_STATS;

/**
 * MongoDB implementation of {@link IMCIdentityDB}.
 *
 * <p>Each player has one document in {@code player_stats}, keyed by the player UUID. Every operation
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

    private static final int DUPLICATE_KEY = 11000;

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

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> initializeSchema() {
        // Every document is keyed by the player UUID as its _id, so no index is needed.
        return CompletableFuture.completedFuture(null);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> createPlayer(UUID playerUuid, PlayerStats stats) {
        return worker.writeOrThrow(() -> database.getCollection(COLLECTION_STATS).updateOne(
            MongoDocuments.byPlayer(playerUuid),
            new Document("$setOnInsert", MongoDocuments.toStatsDocument(stats)),
            new UpdateOptions().upsert(true)), "Failed to create the player's stats in MongoDB");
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
