package io.github.mcoriax.mcidentity.bukkit.commands.utils;

import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;
import io.github.mcoriax.mcidentity.bukkit.MCIdentityPlugin;
import io.github.mcoriax.mcidentity.bukkit.event.MCIdentityStatAddEvent;
import io.github.mcoriax.mcidentity.common.MCIdentityManager;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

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
     * @param plugin The plugin instance.
     * @param player The player who triggered the update.
     * @param session The player's cached session.
     * @param statType The type of stat to update.
     * @param amount The amount to add to the stat.
     */
    public static void execute(MCIdentityPlugin plugin, Player player, ActiveProfessionSession session, String statType, int amount) {
        PlayerStatsRecord newStats = spend(session.stats(), statType, amount);
        if (newStats == null) {
            player.sendMessage(ChatColor.RED + "Invalid stat type: " + statType);
            return;
        }
        MCIdentityStatAddEvent event = new MCIdentityStatAddEvent(player, player.getUniqueId(), statType, amount);
        Bukkit.getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return;
        }

        // RAM first so the GUI and action bar move at once; the provider then
        // writes storage and refreshes the cache again on completion.
        MCIdentityManager.updateStats(player.getUniqueId(), newStats);
        MCIdentityProvider.instance.updateStats(player.getUniqueId(), newStats).whenComplete((v, ex) -> {
            if (ex != null) {
                plugin.getLogger().log(Level.WARNING, "Failed to update stats for " + player.getName(), ex);
            }
            String result = ex == null
                ? ChatColor.GREEN + "Stats updated successfully! Added " + amount + " to " + statType + "."
                : ChatColor.RED + "Failed to update stats: " + (ex.getMessage() != null ? ex.getMessage() : "Unknown error");
            plugin.scheduler().runForEntity(player, () -> player.sendMessage(result));
        });
    }

    /**
     * Moves stat points into one stat.
     * @param stats The current stats.
     * @param statType The stat to raise.
     * @param amount The points to spend.
     * @return The new stats, or null for an unknown stat.
     */
    private static PlayerStatsRecord spend(PlayerStats stats, String statType, int amount) {
        int energy = stats.getEnergy();
        int health = stats.getHealth();
        int food = stats.getFood();
        int strength = stats.getStrength();
        int defense = stats.getDefense();
        int wisdom = stats.getWisdom();
        int luck = stats.getLuck();
        int agility = stats.getAgility();
        int resilience = stats.getResilience();
        switch (statType) {
            case "energy" -> energy += amount;
            case "health" -> health += amount;
            case "food" -> food += amount;
            case "strength" -> strength += amount;
            case "defense" -> defense += amount;
            case "wisdom" -> wisdom += amount;
            case "luck" -> luck += amount;
            case "agility" -> agility += amount;
            case "resilience" -> resilience += amount;
            default -> {
                return null;
            }
        }
        return new PlayerStatsRecord(stats.getStatPoints() - amount,
            energy, health, food, strength, defense, wisdom, luck, agility, resilience);
    }
}
