package io.github.mcoriax.mcidentity.common.central;

import static org.junit.jupiter.api.Assertions.assertFalse;
import java.util.Map;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutionException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Exercises {@link MCIdentityCentralServer} against a stub HTTP server,
 * verifying the request lines, authentication header, JSON payloads, and
 * response parsing for the central server protocol.
 */
class MCIdentityCentralServerTest {

    /**
     * One request captured by the stub server.
     * @param method The HTTP method.
     * @param path The request path.
     * @param auth The Authorization header value.
     * @param body The request body.
     */
    record CapturedRequest(String method, String path, String auth, String body) {}

    /**
     * The stub HTTP server standing in for the central server.
     */
    private HttpServer server;

    /**
     * Requests received by the stub server, in arrival order.
     */
    private final ConcurrentLinkedQueue<CapturedRequest> requests = new ConcurrentLinkedQueue<>();

    /**
     * Client under test, pointed at the stub server.
     */
    private MCIdentityCentralServer client;

    /**
     * Status code the stub responds with.
     */
    private volatile int responseStatus = 200;

    /**
     * Body the stub responds with.
     */
    private volatile String responseBody = "{}";

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            requests.add(new CapturedRequest(
                exchange.getRequestMethod(),
                exchange.getRequestURI().getPath(),
                exchange.getRequestHeaders().getFirst("Authorization"),
                new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)));
            byte[] payload = responseBody.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(responseStatus, payload.length == 0 ? -1 : payload.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(payload);
            }
        });
        server.start();
        client = new MCIdentityCentralServer(
            "http://127.0.0.1:" + server.getAddress().getPort(), "secret-token", 5);
    }

    @AfterEach
    void stopServer() {
        client.shutdown();
        server.stop(0);
    }

    /**
     * Returns the single request the test expects the client to have sent.
     * @return The captured request.
     */
    private CapturedRequest onlyRequest() {
        assertEquals(1, requests.size());
        return requests.peek();
    }

    @Test
    void initializeSchemaChecksHealth() throws Exception {
        responseBody = "{\"status\":\"ok\"}";
        client.initializeSchema().get();
        assertEquals("/health", onlyRequest().path());
    }

    @Test
    void initializeSchemaFailsOnBadStatus() {
        responseStatus = 503;
        assertThrows(ExecutionException.class, () -> client.initializeSchema().get());
    }

    @Test
    void playerReadsFailWhenServerUnreachable() throws Exception {
        MCIdentityCentralServer offline = new MCIdentityCentralServer("http://127.0.0.1:1", "secret-token", 1);
        assertThrows(ExecutionException.class, () -> offline.getStat(UUID.randomUUID(), "energy").get());
        offline.shutdown();
    }

    @Test
    void createKeyPostsStatsAndFailsOnBadStatus() throws Exception {
        UUID key = UUID.randomUUID();
        responseStatus = 201;
        client.createKey(key, statsOf(7)).get();

        CapturedRequest request = onlyRequest();
        assertEquals("POST", request.method());
        assertEquals("/v1/keys", request.path());
        JsonObject body = JsonParser.parseString(request.body()).getAsJsonObject();
        assertEquals(key.toString(), body.get("keyUuid").getAsString());
        assertEquals(7, body.getAsJsonObject("stats").get("statPoints").getAsInt());

        responseStatus = 500;
        assertThrows(ExecutionException.class, () -> client.createKey(key, statsOf(1)).get());
    }

    @Test
    void wearingAKeyThatIsTakenIsRefused() throws Exception {
        UUID player = UUID.randomUUID();
        UUID key = UUID.randomUUID();
        responseStatus = 409;
        assertFalse(client.wearKey(player, key).get());
        assertEquals("/v1/players/" + player + "/key", onlyRequest().path());
    }

    @Test
    void getStatsParsesAllFields() throws Exception {
        UUID player = UUID.randomUUID();
        responseBody = "{\"statPoints\":4,\"energy\":1,\"health\":2,\"food\":3,\"strength\":4,\"defense\":5,"
            + "\"wisdom\":6,\"luck\":7,\"agility\":8,\"resilience\":9}";

        PlayerStats stats = client.getStats(player).get().orElseThrow();
        assertEquals("/v1/players/" + player + "/stats", onlyRequest().path());
        assertEquals(4, stats.getStatPoints());
        assertEquals(1, stats.getEnergy());
        assertEquals(9, stats.getResilience());
    }

    @Test
    void statOperationsRejectUnknownKeysWithoutHttp() throws Exception {
        assertEquals(0, client.getStat(UUID.randomUUID(), "energy; drop").get());
        client.addStat(UUID.randomUUID(), "1=1", 3).get();
        assertTrue(requests.isEmpty());
    }

    @Test
    void addStatPostsAmount() throws Exception {
        UUID player = UUID.randomUUID();
        responseStatus = 204;
        responseBody = "";
        client.addStat(player, "luck", 3).get();

        CapturedRequest request = onlyRequest();
        assertEquals("POST", request.method());
        assertEquals("/v1/players/" + player + "/stats/luck/add", request.path());
        assertEquals(3, JsonParser.parseString(request.body()).getAsJsonObject().get("amount").getAsInt());
    }

    @Test
    void changeStatsSendsAllChangesAtOnce() throws Exception {
        UUID player = UUID.randomUUID();
        responseBody = "{\"statPoints\":4,\"energy\":1,\"health\":2,\"food\":3,\"strength\":9,\"defense\":5,"
            + "\"wisdom\":6,\"luck\":7,\"agility\":8,\"resilience\":9}";
        PlayerStats after = client.changeStats(player, Map.of("stat_points", -5, "strength", 5)).get().orElseThrow();
        assertEquals(9, after.getStrength());
        CapturedRequest request = onlyRequest();
        assertEquals("POST", request.method());
        assertEquals("/v1/players/" + player + "/stats/change", request.path());
        JsonObject changes = JsonParser.parseString(request.body()).getAsJsonObject().getAsJsonObject("changes");
        assertEquals(-5, changes.get("statPoints").getAsInt());
        assertEquals(5, changes.get("strength").getAsInt());

        responseStatus = 409;
        assertTrue(client.changeStats(player, Map.of("stat_points", -5)).get().isEmpty());
    }

    @Test
    void pingHealthReportsServerState() throws Exception {
        responseBody = "{\"status\":\"ok\"}";
        assertTrue(client.pingHealth().get());
        assertEquals("/health", onlyRequest().path());

        responseStatus = 503;
        assertEquals(false, client.pingHealth().get());
    }

    @Test
    void pingHealthResolvesFalseWhenServerUnreachable() throws Exception {
        MCIdentityCentralServer offline = new MCIdentityCentralServer("http://127.0.0.1:1", "secret-token", 1);
        assertEquals(false, offline.pingHealth().get());
        offline.shutdown();
    }

    /**
     * Builds stats where every field carries the given value.
     * @param value The value for the stat points and all nine stats.
     * @return The stats.
     */
    private static PlayerStatsRecord statsOf(int value) {
        return new PlayerStatsRecord(value, value, value, value, value, value, value, value, value, value);
    }
}
