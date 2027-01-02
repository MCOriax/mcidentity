package io.github.mcoriax.mcidentity.tools;

import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.api.agent.ToolCaller;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/** A tool only those with its node may use, which by default are operators. */
abstract class AdminIdentityTool implements AgentTool {

    private final String name;
    private final String description;
    private final String schema;

    AdminIdentityTool(String name, String description, String schema) {
        this.name = name;
        this.description = description;
        this.schema = schema;
    }

    @Override
    public final String getName() {
        return name;
    }

    @Override
    public final String getDescription() {
        return description;
    }

    @Override
    public final String getParametersJsonSchema() {
        return schema;
    }

    @Override
    public final List<String> getCategories() {
        return List.of("identity");
    }

    @Override
    public final String getPermission() {
        return "mcoriax.mcidentity.tool." + name;
    }

    @Override
    public final CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
        return run(arguments).exceptionally(error -> "Error: It could not be done. Please try again shortly.");
    }

    abstract CompletableFuture<String> run(Map<String, Object> arguments);
}
