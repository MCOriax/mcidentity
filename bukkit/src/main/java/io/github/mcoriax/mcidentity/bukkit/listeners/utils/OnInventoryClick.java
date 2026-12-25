package io.github.mcoriax.mcidentity.bukkit.listeners.utils;

import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.bukkit.commands.utils.OpenIdentityGui;
import io.github.mcoriax.mcidentity.bukkit.commands.utils.OpenProfessionGui;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.InventoryView;

/**
 * Routes inventory clicks to the plugin's own GUIs. No item moves while one is open.
 */
public final class OnInventoryClick {

    private OnInventoryClick() {
    }

    /**
     * Handles the inventory click event.
     * @param lifecycle The services of the running plugin.
     * @param event The inventory click event.
     */
    public static void execute(MCIdentityLifecycle lifecycle, InventoryClickEvent event) {
        if (!isOwn(event.getView())) {
            return;
        }
        event.setCancelled(true);
        String title = event.getView().getTitle();
        if (OpenIdentityGui.TITLE.equals(title)) {
            HandleIdentityGuiClick.execute(lifecycle, event);
        } else {
            HandleProfessionGuiClick.execute(lifecycle, event);
        }
    }

    /**
     * Checks whether a view shows one of the plugin's own GUIs.
     * @param view The open view.
     * @return True for the identity GUI and the profession list.
     */
    public static boolean isOwn(InventoryView view) {
        String title = view.getTitle();
        return OpenIdentityGui.TITLE.equals(title) || OpenProfessionGui.TITLE.equals(title);
    }
}
