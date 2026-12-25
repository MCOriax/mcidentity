package io.github.mcoriax.mcidentity.bukkit.listeners;

import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.bukkit.listeners.utils.OnInventoryClick;
import io.github.mcoriax.mcidentity.bukkit.listeners.utils.OnPlayerDeath;
import io.github.mcoriax.mcidentity.bukkit.listeners.utils.OnPlayerJoin;
import io.github.mcoriax.mcidentity.bukkit.listeners.utils.OnPlayerQuit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

/**
 * Routes the player lifecycle and GUI events to their handlers.
 */
public class MCIdentityListener implements Listener {

    /**
     * The plugin instance.
     */
    private final MCIdentityLifecycle lifecycle;

    /**
     * Creates a new MCIdentityListener.
     * @param lifecycle The services of the running plugin.
     */
    public MCIdentityListener(MCIdentityLifecycle lifecycle) {
        this.lifecycle = lifecycle;
    }

    /**
     * Loads the joining player's character and worn profession.
     * @param event The join event being handled.
     */
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        OnPlayerJoin.execute(lifecycle, event);
    }

    /**
     * Flushes the leaving player's state and drops their cached session.
     * @param event The quit event being handled.
     */
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        OnPlayerQuit.execute(lifecycle, event);
    }

    /**
     * Handles clicks inside the plugin's own GUIs.
     * @param event The inventory click event being handled.
     */
    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        OnInventoryClick.execute(lifecycle, event);
    }

    /**
     * Refuses drags while one of the plugin's own GUIs is open, so no item is left in it.
     * @param event The inventory drag event being handled.
     */
    @EventHandler
    public void onInventoryDrag(InventoryDragEvent event) {
        if (OnInventoryClick.isOwn(event.getView())) {
            event.setCancelled(true);
        }
    }

    /**
     * Restores the dying player's current stats for the respawn.
     * @param event The player death event being handled.
     */
    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        OnPlayerDeath.execute(lifecycle, event);
    }
}
