package io.github.mcoriax.mcidentity.bukkit.listeners;

import io.github.mcoriax.mcidentity.bukkit.key.IdentityKeyItem;
import io.github.mcoriax.mcidentity.bukkit.key.KeyWearing;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;

/** A right click with an identity key wears it. The head is never placed as a block. */
public class IdentityKeyListener implements Listener {

    private final KeyWearing wearing;

    public IdentityKeyListener(KeyWearing wearing) {
        this.wearing = wearing;
    }

    // A click in the air counts as cancelled from the start, so cancelled events are handled too.
    @EventHandler(priority = EventPriority.HIGH)
    public void onUse(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        IdentityKeyItem.keyOf(event.getItem()).ifPresent(key -> {
            event.setCancelled(true);
            wearing.wear(event.getPlayer(), key);
        });
    }

    @EventHandler(ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        if (IdentityKeyItem.keyOf(event.getItemInHand()).isPresent()) {
            event.setCancelled(true);
        }
    }
}
