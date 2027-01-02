package io.github.mcoriax.mcidentity.bukkit.event;

import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

/** A player put an identity key on. Their session holds its stats. */
public class MCIdentityKeyWearEvent extends MCIdentityEvent {

    private static final HandlerList HANDLERS = new HandlerList();
    private final Player player;
    private final UUID keyUuid;

    public MCIdentityKeyWearEvent(Player player, UUID keyUuid) {
        this.player = player;
        this.keyUuid = keyUuid;
    }

    public Player getPlayer() {
        return player;
    }

    public UUID getKeyUuid() {
        return keyUuid;
    }

    @Override
    public @NotNull HandlerList getHandlers() {
        return HANDLERS;
    }

    public static @NotNull HandlerList getHandlerList() {
        return HANDLERS;
    }
}
