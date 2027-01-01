package io.github.mcoriax.mcidentity.bukkit.event;

import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;

/** Fired after a player's agility dodged an attack, so an extension can react to it. */
public class MCIdentityDodgeEvent extends MCIdentityEvent {

    private static final HandlerList HANDLERS = new HandlerList();

    private final Player player;
    private final Entity damager;

    /**
     * @param player The player who dodged.
     * @param damager What attacked.
     */
    public MCIdentityDodgeEvent(Player player, Entity damager) {
        this.player = player;
        this.damager = damager;
    }

    /** {@return who dodged} */
    public Player getPlayer() {
        return player;
    }

    /** {@return what attacked} */
    public Entity getDamager() {
        return damager;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    /** {@return the handlers, as the server needs them} */
    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
