package io.github.mcoriax.mcidentity.bukkit.commands.utils;

import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.bukkit.event.MCIdentityStatAddEvent;
import io.github.mcoriax.mcidentity.bukkit.tabcompleter.MCIdentityTabCompleter;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.logging.Level;

/**
 * Spends stat points on one stat, in the session and in storage.
 */
public final class UpdateIdentityStats {

    private UpdateIdentityStats() {
    }

    /**
     * Fires {@link MCIdentityStatAddEvent}, spends the points unless it is cancelled,
     * and tells the player the result. Call it on the player's thread.
     * @param lifecycle The services of the running plugin.
     * @param player The player who triggered the update.
     * @param statType The type of stat to update.
     * @param amount The amount to add to the stat.
     */
    public static void execute(MCIdentityLifecycle lifecycle, Player player, String statType, int amount) {
        if (!MCIdentityTabCompleter.STAT_NAMES.contains(statType)) {
            player.sendMessage(ChatColor.RED + "Invalid stat type: " + statType);
            return;
        }
        MCIdentityStatAddEvent event = new MCIdentityStatAddEvent(player, player.getUniqueId(), statType, amount);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return;
        }

        lifecycle.provider().changeStats(player.getUniqueId(),
                Map.of("stat_points", -amount, statType, amount)).whenComplete((stats, ex) -> {
            if (ex != null) {
                lifecycle.plugin().getLogger().log(Level.WARNING, "Failed to update stats for " + player.getName(), ex);
            }
            String result;
            if (ex != null) {
                result = ChatColor.RED + "Failed to update stats. Please try again.";
            } else if (stats.isEmpty()) {
                result = ChatColor.RED + "Not enough stat points!";
            } else {
                result = ChatColor.GREEN + "Stats updated successfully! Added " + amount + " to " + statType + ".";
            }
            lifecycle.scheduler().runForEntity(player, () -> player.sendMessage(result));
        });
    }
}
