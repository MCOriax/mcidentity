package io.github.mcoriax.mcidentity.common.central;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.mcengine.mclibs.common.central.CentralHttpClient;
import io.github.mcengine.mclibs.common.text.ErrorText;

import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.logging.Logger;

/**
 * The central server as a storage backend sees it. MCIdentity and its add-ons
 * share it.
 *
 * <p>{@link CentralHttpClient} from MCLibs does the HTTP work and fails the
 * future of a call that failed. A storage backend must degrade instead, so here
 * writes complete after logging and reads answer their fallback. Closing waits
 * for the requests still running, because the last writes of a session are sent
 * while the server stops.</p>
 */
public final class CentralStorageClient implements AutoCloseable {

    private static final Logger LOGGER = Logger.getLogger(CentralStorageClient.class.getName());

    /** Seconds past the request timeout before a call counts as lost. */
    private static final int GRACE_SECONDS = 5;

    private final CentralHttpClient http;
    private final int timeoutSeconds;
    private final Set<CompletableFuture<?>> running = ConcurrentHashMap.newKeySet();

    /**
     * Creates a client.
     * @param baseUrl The server URL, with or without a trailing slash.
     * @param token The bearer token.
     * @param timeoutSeconds The connect and request timeout.
     * @throws IllegalArgumentException When the URL does not start with http:// or https://.
     */
    public CentralStorageClient(String baseUrl, String token, int timeoutSeconds) {
        this.http = new CentralHttpClient(baseUrl, token, Duration.ofSeconds(timeoutSeconds));
        this.timeoutSeconds = timeoutSeconds;
    }

    /**
     * Sends a request and returns whatever the server answers.
     * @param method The HTTP method.
     * @param path The path after the server URL.
     * @param body The JSON body, or null for none.
     * @return A future with the response, whatever its status. It fails when the server cannot be reached.
     */
    public CompletableFuture<HttpResponse<String>> send(String method, String path, JsonObject body) {
        return track(http.send(method, path, body));
    }

    /**
     * Sends a change, logging a failure.
     * @param method The HTTP method.
     * @param path The path after the server URL.
     * @param body The JSON body, or null for none.
     * @return A future that completes once the call has finished, even when it failed.
     */
    public CompletableFuture<Void> write(String method, String path, JsonObject body) {
        return track(http.write(method, path, body).exceptionally(error -> {
            LOGGER.warning(() -> method + " " + path + ": " + ErrorText.of(error));
            return null;
        }));
    }

    /**
     * Reads a resource, logging every failure except 404.
     * @param path The path after the server URL.
     * @param fallback The answer when the server does not have the resource or the call failed.
     * @param parser Turns the reply into the value.
     * @param <T> The value type.
     * @return A future with the value, or the fallback.
     */
    public <T> CompletableFuture<T> read(String path, T fallback, Function<JsonElement, T> parser) {
        return track(http.read(path, fallback, parser).exceptionally(error -> {
            LOGGER.warning(() -> "GET " + path + ": " + ErrorText.of(error));
            return fallback;
        }));
    }

    /** {@return a future that completes when the server's {@code /health} answers, and fails otherwise} */
    public CompletableFuture<Void> checkHealth() {
        return track(http.checkHealth());
    }

    /**
     * Asks whether the server is online, which also wakes a suspended deployment.
     * @return A future with the answer. It never fails.
     */
    public CompletableFuture<Boolean> pingHealth() {
        return checkHealth()
            .handle((ignored, error) -> error == null)
            .completeOnTimeout(false, timeoutSeconds + GRACE_SECONDS, TimeUnit.SECONDS);
    }

    /** Waits for the running requests, no longer than their timeout, then closes the connections. */
    @Override
    public void close() {
        CompletableFuture.allOf(running.toArray(CompletableFuture[]::new))
            .completeOnTimeout(null, timeoutSeconds + GRACE_SECONDS, TimeUnit.SECONDS)
            .exceptionally(error -> null)
            .join();
        http.close();
    }

    private <T> CompletableFuture<T> track(CompletableFuture<T> call) {
        running.add(call);
        call.whenComplete((result, error) -> running.remove(call));
        return call;
    }
}
