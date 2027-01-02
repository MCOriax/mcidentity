package io.github.mcoriax.mcidentity.tools;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/** Gives new identity keys to an online player. */
public final class GiveIdentityKeyTool extends AdminIdentityTool {

    public static final String NAME = "mcidentity_give_key";
    private static final int MOST = 64;

    private final IdentityToolPort port;

    public GiveIdentityKeyTool(IdentityToolPort port) {
        super(NAME, "Give new identity keys to an online player. An identity key owns its own stats.",
            "{\"type\":\"object\",\"properties\":{\"player\":{\"type\":\"string\"},"
                + "\"amount\":{\"type\":\"integer\",\"minimum\":1,\"maximum\":64}},"
                + "\"required\":[\"player\"],\"additionalProperties\":false}");
        this.port = port;
    }

    /** It makes an item, so a person confirms it and MCAgents never runs it twice for one request. */
    @Override
    public boolean needsConfirmation() {
        return true;
    }

    @Override
    CompletableFuture<String> run(Map<String, Object> arguments) {
        Object player = arguments.get("player");
        int amount = arguments.get("amount") instanceof Number number ? number.intValue() : 1;
        if (!(player instanceof String name) || name.isBlank() || amount < 1 || amount > MOST) {
            return CompletableFuture.completedFuture("Error: Give a player name and an amount from 1 to 64.");
        }
        return port.giveKeys(name, amount).thenApply(given -> given
            ? "Gave " + amount + " identity key(s) to " + name + "."
            : "Error: That player is not online.");
    }
}
