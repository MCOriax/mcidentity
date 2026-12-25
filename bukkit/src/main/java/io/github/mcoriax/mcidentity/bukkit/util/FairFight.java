package io.github.mcoriax.mcidentity.bukkit.util;

import org.bukkit.NamespacedKey;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Tameable;
import org.bukkit.persistence.PersistentDataType;

/**
 * Tells which entities give combat EXP. Players, armor stands, tamed animals
 * and mobs from a spawner or a spawn egg give none, because they can be fought
 * without end.
 */
public final class FairFight {

    private static final NamespacedKey FARMED = new NamespacedKey("mcidentity", "farmed_mob");

    private FairFight() {
    }

    /**
     * Checks the other side of a fight.
     * @param opponent The entity a player hits, kills or is hit by; may be null.
     * @return True when the fight may give EXP.
     */
    public static boolean pays(Entity opponent) {
        return opponent instanceof LivingEntity
            && !(opponent instanceof Player)
            && !(opponent instanceof ArmorStand)
            && !(opponent instanceof Tameable tameable && tameable.isTamed())
            && !isFarmed(opponent);
    }

    /**
     * Finds who attacks.
     * @param damager The entity that does the damage.
     * @return The shooter of a projectile, or null when no entity shot it; otherwise the entity itself.
     */
    public static Entity attacker(Entity damager) {
        if (damager instanceof Projectile projectile) {
            return projectile.getShooter() instanceof Entity shooter ? shooter : null;
        }
        return damager;
    }

    /**
     * Remembers that a mob came from a spawner or a spawn egg.
     * @param mob The mob.
     */
    public static void markFarmed(Entity mob) {
        mob.getPersistentDataContainer().set(FARMED, PersistentDataType.BYTE, (byte) 1);
    }

    /**
     * Checks where a mob came from.
     * @param mob The mob.
     * @return True for a mob from a spawner or a spawn egg.
     */
    public static boolean isFarmed(Entity mob) {
        return mob.getPersistentDataContainer().has(FARMED, PersistentDataType.BYTE);
    }
}
