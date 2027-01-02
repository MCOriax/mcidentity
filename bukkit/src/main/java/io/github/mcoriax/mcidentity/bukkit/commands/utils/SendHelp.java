package io.github.mcoriax.mcidentity.bukkit.commands.utils;

import io.github.mcoriax.mcidentity.api.model.IdentityStorage;
import io.github.mcoriax.mcidentity.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;

import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class SendHelp {
    /**
     * Send the help message to a player, listing only the commands the
     * player's permissions open.
     * @param provider The provider.
     * @param player The player to send help to.
     */
    public static void execute(MCIdentityProvider provider, Player player) {
        player.sendMessage("" + ChatColor.GOLD + ChatColor.BOLD + "--- MCIdentity Help ---");
        sendIfPermitted(player, Permissions.USE, helpLine("/identity", "Show this help."));
        sendIfPermitted(player, Permissions.HELP, helpLine("/identity help", "Show this help message."));
        sendIfPermitted(player, Permissions.CHECK, helpLine("/identity check", "Show your stats."));
        sendIfPermitted(player, Permissions.STATS, helpLine("/identity stats <get|add>", "View or upgrade your stats."));
        sendIfPermitted(player, Permissions.UNWEAR, helpLine("/identity unwear", "Take your identity key off."));
        sendIfPermitted(player, Permissions.KEY_GIVE,
            helpLine("/identity key give [player] [amount]", "Give out new identity keys."));
        sendIfPermitted(player, Permissions.DROP_ON_DEATH_SET,
            helpLine("/identity drop_on_death set <true|false>", "Decide whether death drops the identity key."));
        IdentityStorage[] storages = provider.areItemsAvailable() ? IdentityStorage.values() : new IdentityStorage[0];
        for (IdentityStorage storage : storages) {
            String command = "/identity " + storage.key();
            if (provider.isStorageEnabled(storage)) {
                sendIfPermitted(player, Permissions.SUB_COMMANDS.get(storage.key()),
                    helpLine(command + " [page]", "Open the " + storage.key() + " of your identity."));
            }
            sendIfPermitted(player, Permissions.setNode(storage),
                helpLine(command + " set <true|false>", "Decide whether identities have an " + storage.key() + "."));
        }
        sendIfPermitted(player, Permissions.VERSION, helpLine("/identity version check", "Check for a newer version."));
    }

    /**
     * Sends one help line when the player holds the node it documents.
     * @param player The player to send help to.
     * @param node The node the documented command requires.
     * @param line The formatted help line.
     */
    private static void sendIfPermitted(Player player, String node, String line) {
        if (Permissions.grants(player, node)) {
            player.sendMessage(line);
        }
    }

    /**
     * Creates a formatted help line.
     * @param command The command text.
     * @param description The description text.
     * @return The formatted line.
     */
    private static String helpLine(String command, String description) {
        return ChatColor.YELLOW + command + ChatColor.GRAY + " - " + description;
    }
}
