package io.github.mcoriax.mcidentity.bukkit.commands.utils;

import io.github.mcengine.mclibs.common.text.ErrorText;
import io.github.mcoriax.mcidentity.api.model.IdentityStorage;
import io.github.mcoriax.mcidentity.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Locale;

/**
 * Runs {@code /identity inventory} and {@code /identity enderchest}: a player opens a page, and an operator or the
 * console decides whether identities have one.
 */
public final class HandleStorageCommand {

    /** The word that turns the storage on or off. */
    public static final String SET = "set";

    private HandleStorageCommand() {
    }

    /**
     * Reports whether the arguments turn a storage on or off, which the console may do too.
     * @param args The arguments of {@code /identity}.
     * @return true for {@code inventory set} and {@code enderchest set}.
     */
    public static boolean isSet(String[] args) {
        return args.length > 1 && args[1].equalsIgnoreCase(SET) && Permissions.storage(args[0]).isPresent();
    }

    /**
     * Turns a storage on or off for every identity.
     * @param provider The provider.
     * @param sender Who asks.
     * @param storage The storage.
     * @param args The arguments of {@code /identity}.
     */
    public static void set(MCIdentityProvider provider, CommandSender sender, IdentityStorage storage, String[] args) {
        String value = args.length == 3 ? args[2].toLowerCase(Locale.ROOT) : "";
        if (!value.equals("true") && !value.equals("false")) {
            sender.sendMessage(ChatColor.RED + "Usage: /identity " + storage.key() + " set <true|false>");
            return;
        }
        boolean enabled = Boolean.parseBoolean(value);
        provider.setStorageEnabled(storage, enabled).whenComplete((done, error) -> sender.sendMessage(error == null
            ? ChatColor.GREEN + (enabled ? "Every identity has its own " + storage.key() + " now."
                : "Identities have no " + storage.key() + " anymore. Stored items stay and come back with set true.")
            : ChatColor.RED + "It was not saved: " + ErrorText.of(error)));
    }

    /**
     * Opens a page for a player.
     * @param provider The provider.
     * @param player The player.
     * @param storage The storage.
     * @param args The arguments of {@code /identity}, with the page as the second one, or without.
     */
    public static void open(MCIdentityProvider provider, Player player, IdentityStorage storage, String[] args) {
        String page = args.length > 1 ? args[1] : "1";
        if (args.length > 2 || !page.matches("[1-9][0-9]{0,5}")) {
            player.sendMessage(ChatColor.RED + "Usage: /identity " + storage.key() + " [page]");
            return;
        }
        provider.openStorage(player.getUniqueId(), storage, Integer.parseInt(page)).exceptionally(error -> {
            player.sendMessage(ChatColor.RED + ErrorText.of(error));
            return false;
        });
    }
}
