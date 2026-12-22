package io.github.mcoriax.mcidentity.bukkit.commands.utils;

import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.bukkit.MCIdentityPlugin;
import io.github.mcoriax.mcidentity.common.MCIdentityManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Optional;

public class HandleStatsCommand {
    /**
     * Handle the /identity stats command.
     * @param plugin The plugin instance.
     * @param player The player who issued the command.
     * @param args The command arguments.
     */
    public static void execute(MCIdentityPlugin plugin, Player player, String[] args) {
        Optional<ActiveProfessionSession> optSession = MCIdentityManager.getSession(player.getUniqueId());
        if (optSession.isEmpty()) {
            player.sendMessage(ChatColor.RED + "Your profession data is not loaded yet!");
            return;
        }

        ActiveProfessionSession session = optSession.get();

        if (args.length == 1 || (args.length >= 2 && args[1].equalsIgnoreCase("get"))) {
            int points = session.stats().getStatPoints();
            player.sendMessage("" + ChatColor.GOLD + ChatColor.BOLD + "--- Stats ---");
            player.sendMessage(ChatColor.GRAY + "Remaining Stat Points: " + points);
            return;
        }

        if (args.length >= 4 && args[1].equalsIgnoreCase("add")) {
            String statType = args[2].toLowerCase();
            int amount;
            try {
                amount = Integer.parseInt(args[3]);
                if (amount <= 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                player.sendMessage(ChatColor.RED + "Invalid amount! Please enter a positive integer.");
                return;
            }

            int currentPoints = session.stats().getStatPoints();
            if (currentPoints < amount) {
                player.sendMessage(ChatColor.RED + "Not enough stat points! You only have " + currentPoints + " points.");
                return;
            }

            UpdateIdentityStats.execute(plugin, player, session, statType, amount);
            return;
        }

        player.sendMessage(ChatColor.RED + "Usage: /identity stats <get|add <stat_type> <amount>>");
    }
}
