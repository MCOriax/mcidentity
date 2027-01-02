package io.github.mcoriax.mcidentity.api.model;

import java.util.UUID;

/**
 * What MCIdentity keeps in RAM about an online player who wears an identity key.
 *
 * @param playerUuid The player's UUID.
 * @param keyUuid The identity key the player wears.
 * @param stats The key's stats and unspent stat points.
 * @param currentHealth The health left, from 0 to the health stat.
 * @param currentEnergy The energy left, from 0 to the energy stat.
 * @param currentFood The food left, from 0 to the food stat.
 */
public record IdentitySession(
    UUID playerUuid,
    UUID keyUuid,
    PlayerStats stats,
    double currentHealth,
    double currentEnergy,
    double currentFood
) {

    /**
     * @param stats The new stats.
     * @return A copy with them.
     */
    public IdentitySession withStats(PlayerStats stats) {
        return new IdentitySession(playerUuid, keyUuid, stats, currentHealth, currentEnergy, currentFood);
    }

    /**
     * @param currentHealth The new health left.
     * @return A copy with it.
     */
    public IdentitySession withCurrentHealth(double currentHealth) {
        return new IdentitySession(playerUuid, keyUuid, stats, currentHealth, currentEnergy, currentFood);
    }

    /**
     * @param currentEnergy The new energy left.
     * @return A copy with it.
     */
    public IdentitySession withCurrentEnergy(double currentEnergy) {
        return new IdentitySession(playerUuid, keyUuid, stats, currentHealth, currentEnergy, currentFood);
    }

    /**
     * @param currentFood The new food left.
     * @return A copy with it.
     */
    public IdentitySession withCurrentFood(double currentFood) {
        return new IdentitySession(playerUuid, keyUuid, stats, currentHealth, currentEnergy, currentFood);
    }
}
