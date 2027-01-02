package io.github.mcoriax.mcidentity.bukkit.key;

import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import org.bukkit.entity.Player;

import java.util.concurrent.CompletableFuture;
import java.util.stream.IntStream;

/** Makes new keys and hands their items to a player. */
public final class KeyGiving {

    /** The most keys of one command or tool call. */
    public static final int MOST = 64;

    private final MCIdentityLifecycle lifecycle;

    public KeyGiving(MCIdentityLifecycle lifecycle) {
        this.lifecycle = lifecycle;
    }

    /**
     * @param player Who gets the items. A key of a player who left meanwhile stays unworn and unused.
     * @param amount How many keys, from 1 to {@link #MOST}.
     * @return A future that completes once every item is handed over.
     */
    public CompletableFuture<Void> give(Player player, int amount) {
        return CompletableFuture.allOf(IntStream.range(0, amount).mapToObj(i ->
            lifecycle.provider().createKey().thenCompose(key -> {
                CompletableFuture<Void> given = new CompletableFuture<>();
                lifecycle.scheduler().runForEntity(player, () -> {
                    KeyWearing.give(player, IdentityKeyItem.create(key));
                    given.complete(null);
                }, () -> given.completeExceptionally(new IllegalStateException("The player left")));
                return given;
            })).toArray(CompletableFuture[]::new));
    }
}
