package io.github.mcoriax.mcidentity.bukkit.event;

import io.github.mcoriax.mcidentity.api.model.KeyCause;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/** An identity key came off a player. */
public class MCIdentityKeyUnwearEvent extends MCIdentityEvent {

    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final UUID keyUuid;
    private final KeyCause cause;

    public MCIdentityKeyUnwearEvent(Player player, UUID keyUuid, KeyCause cause) {
        this.player = player;
        this.keyUuid = keyUuid;
        this.cause = cause;
    }

    public Player getPlayer() {
        return player;
    }

    public UUID getKeyUuid() {
        return keyUuid;
    }

    public KeyCause getCause() {
        return cause;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static @NotNull HandlerList getHandlerList() {
        return HANDLERS;
    }
}
