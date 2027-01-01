package io.github.mcoriax.mcidentity.bukkit.commands.utils;

import io.github.mcoriax.mcidentity.api.model.IdentitySession;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

/** Writes a player's stats to them, for {@code /identity check}. */
public final class RenderIdentityInfo {

    private RenderIdentityInfo() {
    }

    /**
     * @param player Who reads.
     * @param session Their session.
     */
    public static void execute(Player player, IdentitySession session) {
        PlayerStats stats = session.stats();
        player.sendMessage("" + ChatColor.GOLD + ChatColor.BOLD + "--- Identity ---");
        player.sendMessage(line("Stat Points", stats.getStatPoints(), ChatColor.GREEN));
        player.sendMessage(line("Health", stats.getHealth(), ChatColor.RED));
        player.sendMessage(line("Energy", stats.getEnergy(), ChatColor.BLUE));
        player.sendMessage(line("Food", stats.getFood(), ChatColor.GOLD));
        player.sendMessage(line("Strength", stats.getStrength(), ChatColor.DARK_RED));
        player.sendMessage(line("Defense", stats.getDefense(), ChatColor.GRAY));
        player.sendMessage(line("Wisdom", stats.getWisdom(), ChatColor.LIGHT_PURPLE));
        player.sendMessage(line("Luck", stats.getLuck(), ChatColor.GOLD));
        player.sendMessage(line("Agility", stats.getAgility(), ChatColor.YELLOW));
        player.sendMessage(line("Resilience", stats.getResilience(), ChatColor.DARK_GREEN));
    }

    private static String line(String name, int value, ChatColor color) {
        return ChatColor.GRAY + name + ": " + color + value;
    }
}
