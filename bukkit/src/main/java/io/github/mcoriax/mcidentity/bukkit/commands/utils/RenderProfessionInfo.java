package io.github.mcoriax.mcidentity.bukkit.commands.utils;

import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;
import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

/**
 * Prints a player's worn profession, its progress, and the player's stats.
 */
public final class RenderProfessionInfo {

    private RenderProfessionInfo() {
    }

    /**
     * Renders the session to the player's chat.
     * @param lifecycle The services of the running plugin.
     * @param player The player to display info to.
     * @param session The player's cached session.
     */
    public static void execute(MCIdentityLifecycle lifecycle, Player player, ActiveProfessionSession session) {
        PlayerStats stats = session.stats();
        player.sendMessage("" + ChatColor.GOLD + ChatColor.BOLD + "--- Profession Data ---");

        player.sendMessage(infoLine("Profession", lifecycle.provider().getProfession(session.professionCode()).displayName(), ChatColor.GREEN));
        player.sendMessage(infoLine("Level", String.valueOf(session.progress().getLevel()), ChatColor.YELLOW));
        player.sendMessage(infoLine("Exp", String.valueOf(session.progress().getExp()), ChatColor.YELLOW));
        player.sendMessage(infoLine("Stat Points", String.valueOf(stats.getStatPoints()), ChatColor.YELLOW));

        player.sendMessage(infoLine("Health", String.valueOf(stats.getHealth()), ChatColor.RED));
        player.sendMessage(infoLine("Food", String.valueOf(stats.getFood()), ChatColor.GOLD));
        player.sendMessage(infoLine("Energy", String.valueOf(stats.getEnergy()), ChatColor.BLUE));
        player.sendMessage(infoLine("Strength", String.valueOf(stats.getStrength()), ChatColor.DARK_RED));
        player.sendMessage(infoLine("Defense", String.valueOf(stats.getDefense()), ChatColor.GRAY));
        player.sendMessage(infoLine("Wisdom", String.valueOf(stats.getWisdom()), ChatColor.LIGHT_PURPLE));
        player.sendMessage(infoLine("Luck", String.valueOf(stats.getLuck()), ChatColor.GOLD));
        player.sendMessage(infoLine("Agility", String.valueOf(stats.getAgility()), ChatColor.YELLOW));
        player.sendMessage(infoLine("Resilience", String.valueOf(stats.getResilience()), ChatColor.DARK_GREEN));
    }

    /**
     * Creates a formatted info line.
     * @param label The label text.
     * @param value The value text.
     * @param valueColor The color for the value text.
     * @return The formatted line.
     */
    private static String infoLine(String label, String value, ChatColor valueColor) {
        return ChatColor.GRAY + label + ": " + valueColor + value;
    }
}
