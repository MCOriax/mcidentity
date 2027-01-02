package io.github.mcoriax.mcidentity.tools;

/** Takes the caller's own identity key off. */
public final class UnwearMyKeyTool extends OwnIdentityTool {

    public static final String NAME = "mcidentity_unwear_my_key";

    public UnwearMyKeyTool(IdentityToolPort port) {
        super(port, NAME, "Take the calling player's own identity key off and hand them its item. Only when the "
            + "player asks for it. Takes no arguments.", identity -> "");
    }

    @Override
    protected java.util.concurrent.CompletableFuture<String> answer(java.util.UUID playerUuid, IdentityToolPort port) {
        return port.unwearKey(playerUuid).thenApply(done -> "The key is being taken off. The player is told the result.");
    }
}
