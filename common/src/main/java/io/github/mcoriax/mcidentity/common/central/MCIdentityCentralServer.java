package io.github.mcoriax.mcidentity.common.central;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.mcengine.mclibs.common.central.CentralServerException;
import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;
import io.github.mcoriax.mcidentity.api.model.KeyCause;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;
import io.github.mcoriax.mcidentity.common.db.StatKeys;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Central server implementation of {@link IMCIdentityDB}.
 *
 * <p>Instead of opening a database connection, every operation is a JSON call
 * to the MCIdentity central REST server, which owns the data for the whole
 * network. One {@link CentralStorageClient} serves every request asynchronously,
 * so the game thread is never blocked. Every player
 * resource lives under {@code /v1/players/{playerUuid}}.</p>
 *
 * <p>A failed call fails its future.</p>
 */
public class MCIdentityCentralServer implements IMCIdentityDB {

    /**
     * Base path of every player resource.
     */
    private static final String PATH_PLAYERS = "/v1/players/";

    /**
     * The stats resource below a player.
     */
    private static final String PATH_STATS = "/stats";
    private static final String PATH_KEY = "/key";
    private static final String PATH_DROP_ON_DEATH = "/v1/options/drop-on-death";
    private static final int NOT_FOUND = 404;
    private static final int CONFLICT = 409;

    /**
     * The pooled HTTP client carrying the API key.
     */
    private final CentralStorageClient http;

    /**
     * Creates the client for a central server.
     * @param baseUrl The server's base URL.
     * @param token The API key: an issued key, which signs every request, or the master key.
     * @param timeoutSeconds The request timeout.
     */
    public MCIdentityCentralServer(String baseUrl, String token, int timeoutSeconds) {
        this.http = new CentralStorageClient(baseUrl, token, timeoutSeconds);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> initializeSchema() {
        return http.checkHealth();
    }

    @Override
    public CompletableFuture<Void> createKey(UUID keyUuid, PlayerStats stats) {
        JsonObject body = new JsonObject();
        body.addProperty("keyUuid", keyUuid.toString());
        body.add("stats", toStatsJson(stats));
        return http.write("POST", "/v1/keys", body);
    }

    @Override
    public CompletableFuture<Optional<UUID>> getWornKey(UUID playerUuid) {
        return http.readOrThrow(PATH_PLAYERS + playerUuid + PATH_KEY, Optional.empty(),
            json -> Optional.of(keyOf(json.getAsJsonObject())));
    }

    @Override
    public CompletableFuture<Boolean> wearKey(UUID playerUuid, UUID keyUuid) {
        JsonObject body = new JsonObject();
        body.addProperty("keyUuid", keyUuid.toString());
        return change("POST", PATH_PLAYERS + playerUuid + PATH_KEY, body).thenApply(Optional::isPresent);
    }

    @Override
    public CompletableFuture<Optional<UUID>> unwearKey(UUID playerUuid, KeyCause cause) {
        return change("DELETE", PATH_PLAYERS + playerUuid + PATH_KEY, null).thenApply(answer ->
            answer.map(text -> keyOf(JsonParser.parseString(text).getAsJsonObject())));
    }

    @Override
    public CompletableFuture<Boolean> getDropOnDeath() {
        return http.readOrThrow(PATH_DROP_ON_DEATH, false,
            json -> json.getAsJsonObject().get("enabled").getAsBoolean());
    }

    @Override
    public CompletableFuture<Void> setDropOnDeath(boolean enabled) {
        JsonObject body = new JsonObject();
        body.addProperty("enabled", enabled);
        return http.write("PUT", PATH_DROP_ON_DEATH, body);
    }

    private static UUID keyOf(JsonObject answer) {
        return UUID.fromString(answer.get("keyUuid").getAsString());
    }

    @Override
    public CompletableFuture<Optional<PlayerStats>> changeStats(UUID playerUuid, Map<String, Integer> changes) {
        StatKeys.requireChangeable(changes.keySet());
        JsonObject amounts = new JsonObject();
        changes.forEach((key, amount) -> amounts.addProperty(StatKeys.STAT_POINTS.equals(key) ? "statPoints" : key, amount));
        JsonObject body = new JsonObject();
        body.add("changes", amounts);
        return change("POST", PATH_PLAYERS + playerUuid + PATH_STATS + "/change", body).thenApply(answer ->
            answer.map(text -> toStats(JsonParser.parseString(text).getAsJsonObject())));
    }

    /** Sends a conditional change: the answer, or empty when the server refused it (409) or has no such player (404). */
    private CompletableFuture<Optional<String>> change(String method, String path, JsonObject body) {
        return http.send(method, path, body).thenApply(response -> {
            if (response.statusCode() == CONFLICT || response.statusCode() == NOT_FOUND) {
                return Optional.empty();
            }
            if (response.statusCode() / 100 != 2) {
                throw new CentralServerException(method, path, response.statusCode());
            }
            return Optional.of(response.body());
        });
    }

    @Override
    public CompletableFuture<Optional<PlayerStats>> getStats(UUID playerUuid) {
        return http.readOrThrow(PATH_PLAYERS + playerUuid + PATH_STATS, Optional.empty(),
            json -> Optional.of(toStats(json.getAsJsonObject())));
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Integer> getStat(UUID playerUuid, String statKey) {
        if (!StatKeys.isValid(statKey)) {
            return CompletableFuture.completedFuture(0);
        }
        return http.readOrThrow(PATH_PLAYERS + playerUuid + PATH_STATS + "/" + statKey, 0,
            json -> json.getAsJsonObject().get("value").getAsInt());
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> updateStats(UUID playerUuid, PlayerStats stats) {
        return http.write("PUT", PATH_PLAYERS + playerUuid + PATH_STATS, toStatsJson(stats));
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> addStat(UUID playerUuid, String statKey, int amount) {
        if (!StatKeys.isValid(statKey)) {
            return CompletableFuture.completedFuture(null);
        }
        JsonObject body = new JsonObject();
        body.addProperty("amount", amount);
        return http.write("POST", PATH_PLAYERS + playerUuid + PATH_STATS + "/" + statKey + "/add", body);
    }

    /**
     * Pings the server's health endpoint, which also wakes a cold server.
     * @return A future with true when the server answers.
     */
    public CompletableFuture<Boolean> pingHealth() {
        return http.pingHealth();
    }

    /** {@inheritDoc} */
    @Override
    public void shutdown() {
        http.close();
    }

    // --- Internal helpers ---

    /**
     * Writes stats as the JSON body the server expects.
     * @param stats The stats.
     * @return The JSON object.
     */
    private static JsonObject toStatsJson(PlayerStats stats) {
        JsonObject body = new JsonObject();
        body.addProperty("statPoints", stats.getStatPoints());
        body.addProperty("energy", stats.getEnergy());
        body.addProperty("health", stats.getHealth());
        body.addProperty("food", stats.getFood());
        body.addProperty("strength", stats.getStrength());
        body.addProperty("defense", stats.getDefense());
        body.addProperty("wisdom", stats.getWisdom());
        body.addProperty("luck", stats.getLuck());
        body.addProperty("agility", stats.getAgility());
        body.addProperty("resilience", stats.getResilience());
        return body;
    }

    /**
     * Reads stats from the server's JSON.
     * @param o The JSON object.
     * @return The stats.
     */
    private static PlayerStats toStats(JsonObject o) {
        return new PlayerStatsRecord(o.get("statPoints").getAsInt(),
            o.get("energy").getAsInt(), o.get("health").getAsInt(), o.get("food").getAsInt(),
            o.get("strength").getAsInt(), o.get("defense").getAsInt(), o.get("wisdom").getAsInt(),
            o.get("luck").getAsInt(), o.get("agility").getAsInt(), o.get("resilience").getAsInt());
    }
}
