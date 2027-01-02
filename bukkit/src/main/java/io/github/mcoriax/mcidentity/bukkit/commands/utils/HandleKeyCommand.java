package io.github.mcoriax.mcidentity.bukkit.commands.utils;

import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.bukkit.key.KeyGiving;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** {@code /identity key give [player] [amount]}. */
public final class HandleKeyCommand {

    public static final String KEY = "key";
    public static final String GIVE = "give";
    private static final String USAGE = ChatColor.RED + "Usage: /identity key give [player] [amount]";

    private HandleKeyCommand() {
    }

    public static void give(MCIdentityLifecycle lifecycle, CommandSender sender, String[] args) {
        String amount = args.length > 3 ? args[3] : "1";
        if (args.length < 2 || args.length > 4 || !args[1].equalsIgnoreCase(GIVE) || !amount.matches("[1-9][0-9]?")
                || Integer.parseInt(amount) > KeyGiving.MOST) {
            sender.sendMessage(USAGE);
            return;
        }
        Player target = args.length > 2 ? Bukkit.getPlayerExact(args[2])
            : sender instanceof Player player ? player : null;
        if (target == null) {
            sender.sendMessage(args.length > 2 ? ChatColor.RED + "That player is not online." : USAGE);
            return;
        }
        new KeyGiving(lifecycle).give(target, Integer.parseInt(amount)).whenComplete((done, error) ->
            sender.sendMessage(error == null
                ? ChatColor.GREEN + "Gave " + amount + " identity key(s) to " + target.getName() + "."
                : ChatColor.RED + "The key could not be made. Please try again."));
    }
}
