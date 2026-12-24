package io.github.mcoriax.mcidentity.bukkit.listeners.utils;

import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.bukkit.commands.utils.OpenIdentityGui;
import io.github.mcoriax.mcidentity.bukkit.commands.utils.OpenProfessionGui;
import org.bukkit.event.inventory.InventoryClickEvent;

/**
 * Routes inventory clicks to the plugin's own GUIs.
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
        String title = event.getView().getTitle();
        if (OpenIdentityGui.TITLE.equals(title)) {
            HandleIdentityGuiClick.execute(lifecycle, event);
        } else if (OpenProfessionGui.TITLE.equals(title)) {
            HandleProfessionGuiClick.execute(lifecycle, event);
        }
    }
}
