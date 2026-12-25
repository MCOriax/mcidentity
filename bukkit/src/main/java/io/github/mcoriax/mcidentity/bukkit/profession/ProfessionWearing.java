package io.github.mcoriax.mcidentity.bukkit.profession;

import io.github.mcoriax.mcidentity.api.model.ActionType;
import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.bukkit.commands.utils.OpenProfessionGui;
import io.github.mcoriax.mcidentity.bukkit.event.MCProfessionEquipEvent;
import io.github.mcoriax.mcidentity.bukkit.event.MCProfessionUnequipEvent;
import io.github.mcoriax.mcidentity.bukkit.listeners.utils.ApplyProfessionListName;
import io.github.mcoriax.mcidentity.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentity.common.BaseProfession;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Locale;
import java.util.UUID;

/**
 * Changes the profession a player wears.
 *
 * <p>The single entry point for {@code /identity wear}, {@code /identity unwear}
 * and the profession GUI. It checks the wearing permission, the swap cooldown
 * and any change already in flight, fires the cancellable
 * {@link MCProfessionEquipEvent} or {@link MCProfessionUnequipEvent}, stores the
 * change through {@link MCIdentityProvider}, logs it, and then refreshes the
 * action bar and tab list. The player's inventory is never touched: a
 * profession is something worn, not a separate character.</p>
 *
 * <p>Call it on the thread that owns the player.</p>
 */
public final class ProfessionWearing {

    private static final String NOT_LOADED = ChatColor.RED + "Your profession data is not loaded yet!";

    private ProfessionWearing() {
    }

    /**
     * Puts on a profession.
     * @param lifecycle The services of the running plugin.
     * @param player The player wearing it.
     * @param requestedCode The profession's code as typed or clicked.
     * @param reopenGui Whether to reopen the profession GUI once done.
     */
    public static void wear(MCIdentityLifecycle lifecycle, Player player, String requestedCode, boolean reopenGui) {
        String code = requestedCode.trim().toLowerCase(Locale.ROOT);
        UUID playerUuid = player.getUniqueId();

        if (!lifecycle.provider().hasProfession(code)) {
            player.sendMessage(ChatColor.RED + "Error: Profession '" + code + "' does not exist!");
            return;
        }
        if (!Permissions.canWear(player, code)) {
            player.sendMessage(ChatColor.RED + "You do not have permission to wear that profession!");
            return;
        }

        String previous = lifecycle.provider().getActiveProfession(playerUuid).orElse(null);
        if (previous == null) {
            player.sendMessage(NOT_LOADED);
            return;
        }
        if (previous.equalsIgnoreCase(code)) {
            player.sendMessage(ChatColor.YELLOW + "You are already wearing that profession.");
            return;
        }
        if (!readyToChange(lifecycle.provider(), player)) {
            return;
        }

        MCProfessionEquipEvent event = new MCProfessionEquipEvent(player, previous, code);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return;
        }

        String displayName = lifecycle.provider().getProfession(code).displayName();
        apply(lifecycle, player, code, ActionType.EQUIP,
                ChatColor.GREEN + "You are now wearing " + displayName + ".", reopenGui);
    }

    /**
     * Takes off the worn profession, returning the player to the base profession.
     * @param lifecycle The services of the running plugin.
     * @param player The player.
     * @param reopenGui Whether to reopen the profession GUI once done.
     */
    public static void unwear(MCIdentityLifecycle lifecycle, Player player, boolean reopenGui) {
        String current = lifecycle.provider().getActiveProfession(player.getUniqueId()).orElse(null);
        if (current == null) {
            player.sendMessage(NOT_LOADED);
            return;
        }
        if (BaseProfession.isBaseProfession(current)) {
            player.sendMessage(ChatColor.RED + "You are not wearing a profession.");
            return;
        }
        if (!readyToChange(lifecycle.provider(), player)) {
            return;
        }

        MCProfessionUnequipEvent event = new MCProfessionUnequipEvent(player, current);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return;
        }

        apply(lifecycle, player, BaseProfession.CODE, ActionType.UNEQUIP,
                ChatColor.GREEN + "Profession removed. You are back to the base Player profession.", reopenGui);
    }

    /**
     * Checks the swap cooldown and any change already in flight.
     * @param provider The provider.
     * @param player The player.
     * @return true when the player may change profession now.
     */
    private static boolean readyToChange(MCIdentityProvider provider, Player player) {
        UUID playerUuid = player.getUniqueId();
        if (provider.isEquipPending(playerUuid)) {
            player.sendMessage(ChatColor.RED + "A profession change is already in progress.");
            return false;
        }
        if (provider.isOnSwapCooldown(playerUuid)) {
            String remaining = provider.formatTime(provider.getRemainingSwapCooldownMillis(playerUuid));
            player.sendMessage(ChatColor.RED + "You must wait " + remaining + " before changing profession!");
            return false;
        }
        return true;
    }

    /**
     * Stores the change, logs it, and refreshes the player once it lands.
     * @param lifecycle The services of the running plugin.
     * @param player The player.
     * @param code The profession now worn.
     * @param actionType The action to log.
     * @param message The message sent on success.
     * @param reopenGui Whether to reopen the profession GUI.
     */
    private static void apply(MCIdentityLifecycle lifecycle, Player player, String code, ActionType actionType,
                              String message, boolean reopenGui) {
        UUID playerUuid = player.getUniqueId();
        MCIdentityProvider provider = lifecycle.provider();
        provider.setEquipPending(playerUuid, true);
        provider.setActiveProfession(playerUuid, code)
            // The change is stored: a log entry that fails, which storage reports itself, does not undo it.
            .thenCompose(v -> provider.logAction(playerUuid, code, actionType).exceptionally(ex -> null))
            .whenComplete((v, ex) -> {
                // Kept outside the player's thread, so a player who left is not locked out.
                if (ex == null) {
                    provider.setSwapCooldown(playerUuid);
                } else {
                    lifecycle.plugin().getLogger().warning("Failed to change the profession of " + player.getName()
                        + ": " + ex.getMessage());
                }
                provider.setEquipPending(playerUuid, false);
                lifecycle.scheduler().runForEntity(player, () -> {
                    if (ex != null) {
                        player.sendMessage(ChatColor.RED + "Failed to change your profession. Please try again.");
                        return;
                    }
                    player.sendMessage(message);
                    if (reopenGui) {
                        OpenProfessionGui.execute(lifecycle, player);
                    }
                });
            });
    }

    /**
     * Redraws the action bar, health and food bars, and the tab list name.
     * @param lifecycle The services of the running plugin.
     * @param player The player.
     */
    public static void refresh(MCIdentityLifecycle lifecycle, Player player) {
        lifecycle.visuals().update(player);
        ApplyProfessionListName.execute(lifecycle, player);
    }
}
