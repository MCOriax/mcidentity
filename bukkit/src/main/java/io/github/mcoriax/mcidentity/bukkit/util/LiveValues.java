package io.github.mcoriax.mcidentity.bukkit.util;

import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.function.UnaryOperator;

/**
 * The health, energy and food a player has left. They stay in the player's own
 * persistent data while the player is away, so leaving does not heal. Call it
 * on the player's thread.
 */
public final class LiveValues {

    private static final NamespacedKey HEALTH = new NamespacedKey("mcidentity", "live_health");
    private static final NamespacedKey ENERGY = new NamespacedKey("mcidentity", "live_energy");
    private static final NamespacedKey FOOD = new NamespacedKey("mcidentity", "live_food");

    private LiveValues() {
    }

    /**
     * Keeps what a leaving player has left.
     * @param player The player.
     * @param session The player's session.
     */
    public static void save(Player player, ActiveProfessionSession session) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        data.set(HEALTH, PersistentDataType.DOUBLE, healthOf(player, session));
        data.set(ENERGY, PersistentDataType.DOUBLE, session.currentEnergy());
        data.set(FOOD, PersistentDataType.DOUBLE, session.currentFood());
    }

    /**
     * Reads what a joining player had left.
     * @param player The player.
     * @return Puts the values into a session. A value that was never saved stays full.
     */
    public static UnaryOperator<ActiveProfessionSession> read(Player player) {
        PersistentDataContainer data = player.getPersistentDataContainer();
        Double health = data.get(HEALTH, PersistentDataType.DOUBLE);
        Double energy = data.get(ENERGY, PersistentDataType.DOUBLE);
        Double food = data.get(FOOD, PersistentDataType.DOUBLE);
        return session -> session
            .withCurrentHealth(left(health, session.stats().getHealth()))
            .withCurrentEnergy(left(energy, session.stats().getEnergy()))
            .withCurrentFood(left(food, session.stats().getFood()));
    }

    private static double left(Double saved, double max) {
        return saved == null ? max : Math.max(0, Math.min(max, saved));
    }

    /**
     * Returns the health a living player has left. A session without health, for
     * example after a totem, takes it from the health bar.
     * @param player The player.
     * @param session The player's session.
     * @return The health, out of the player's health stat.
     */
    public static double healthOf(Player player, ActiveProfessionSession session) {
        double max = session.stats().getHealth();
        double health = session.currentHealth() > 0
            ? session.currentHealth() : player.getHealth() / maxHealthBar(player) * max;
        return Math.min(max, health);
    }

    /**
     * Returns how much health the vanilla bar of a player holds.
     * @param player The player.
     * @return The maximum.
     */
    @SuppressWarnings("deprecation") // It is the value of the max_health attribute, without a null case.
    public static double maxHealthBar(Player player) {
        return player.getMaxHealth();
    }
}
