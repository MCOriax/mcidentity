package io.github.mcoriax.mcidentity.tools;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

/** Turns drop_on_death on or off. */
public final class SetDropOnDeathTool extends AdminIdentityTool {

    public static final String NAME = "mcidentity_set_drop_on_death";

    private final IdentityToolPort port;

    public SetDropOnDeathTool(IdentityToolPort port) {
        super(NAME, "Decide whether a player who dies drops their worn identity key as an item.",
            "{\"type\":\"object\",\"properties\":{\"enabled\":{\"type\":\"boolean\"}},"
                + "\"required\":[\"enabled\"],\"additionalProperties\":false}");
        this.port = port;
    }

    @Override
    CompletableFuture<String> run(Map<String, Object> arguments) {
        if (!(arguments.get("enabled") instanceof Boolean enabled)) {
            return CompletableFuture.completedFuture("Error: Give enabled as true or false.");
        }
        return port.setDropOnDeath(enabled).thenApply(done -> "drop_on_death is " + enabled + " now.");
    }
}
