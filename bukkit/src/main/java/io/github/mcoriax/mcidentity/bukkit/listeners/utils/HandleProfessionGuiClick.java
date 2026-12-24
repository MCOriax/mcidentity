package io.github.mcoriax.mcidentity.bukkit.listeners.utils;

import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.bukkit.commands.utils.OpenIdentityGui;
import io.github.mcoriax.mcidentity.bukkit.commands.utils.OpenProfessionGui;
import io.github.mcoriax.mcidentity.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentity.bukkit.profession.ProfessionWearing;
import io.github.mcoriax.mcidentity.common.BaseProfession;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

/**
 * Handles clicks in the profession list: a click wears the profession, or takes
 * off the one already worn.
 */
public final class HandleProfessionGuiClick {

    private HandleProfessionGuiClick() {
    }

    /**
     * Handles one click.
     * @param lifecycle The services of the running plugin.
     * @param event The inventory click event.
     */
    public static void execute(MCIdentityLifecycle lifecycle, InventoryClickEvent event) {
        Player player = (Player) event.getWhoClicked();
        int slot = event.getRawSlot();

        if (slot < 0 || slot >= event.getView().getTopInventory().getSize()) {
            if (event.getAction() == InventoryAction.MOVE_TO_OTHER_INVENTORY) {
                event.setCancelled(true);
            }
            return;
        }
        event.setCancelled(true);

        if (slot == OpenProfessionGui.BACK_SLOT) {
            OpenIdentityGui.execute(lifecycle, player);
            return;
        }

        String code = professionOf(lifecycle, event.getCurrentItem());
        if (code == null) {
            return;
        }

        String worn = lifecycle.provider().getActiveProfession(player.getUniqueId()).orElse(BaseProfession.CODE);
        if (code.equalsIgnoreCase(worn)) {
            if (!BaseProfession.isBaseProfession(code) && Permissions.grants(player, Permissions.UNWEAR)) {
                player.closeInventory();
                ProfessionWearing.unwear(lifecycle, player, true);
            }
            return;
        }
        if (!Permissions.grants(player, Permissions.WEAR)) {
            player.sendMessage(ChatColor.RED + "You do not have permission to use this command!");
            return;
        }
        player.closeInventory();
        ProfessionWearing.wear(lifecycle, player, code, true);
    }

    /**
     * Reads the profession code stored on a list item.
     * @param lifecycle The services of the running plugin.
     * @param item The clicked item.
     * @return The code, or null for an empty slot or a control.
     */
    private static String professionOf(MCIdentityLifecycle lifecycle, ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        ItemMeta meta = item.getItemMeta();
        return meta.getPersistentDataContainer().get(OpenProfessionGui.professionKey(lifecycle), PersistentDataType.STRING);
    }
}
