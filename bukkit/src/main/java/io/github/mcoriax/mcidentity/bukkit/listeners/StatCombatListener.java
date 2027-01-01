package io.github.mcoriax.mcidentity.bukkit.listeners;

import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.bukkit.event.MCIdentityDodgeEvent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;

import java.util.concurrent.ThreadLocalRandom;

/** What the strength and agility stats do in a fight. */
public class StatCombatListener implements Listener {

    /** Maximum dodge chance a player can reach regardless of agility. */
    private static final double MAX_DODGE_CHANCE = 0.30D;
    /** Dodge chance contributed by each point of agility. */
    private static final double DODGE_CHANCE_PER_AGILITY = 0.002D;

    private final MCIdentityLifecycle lifecycle;

    /**
     * @param lifecycle The services of the running plugin.
     */
    public StatCombatListener(MCIdentityLifecycle lifecycle) {
        this.lifecycle = lifecycle;
    }

    /**
     * Lets agility avoid an attack. A hit a shield already blocked is left alone.
     * @param event The attack.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerTakeDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player)
                || event.getDamage(EntityDamageEvent.DamageModifier.BLOCKING) < 0) {
            return;
        }
        lifecycle.provider().getSession(player.getUniqueId()).ifPresent(session -> {
            if (rollDodge(session.stats().getAgility())) {
                event.setCancelled(true);
                Bukkit.getPluginManager().callEvent(new MCIdentityDodgeEvent(player, event.getDamager()));
                lifecycle.scheduler().runForEntity(player,
                    () -> player.sendMessage(ChatColor.AQUA + "You dodged the attack!"));
            }
        });
    }

    /**
     * Adds the strength bonus to a direct melee hit, before the handlers that read the final damage.
     * Like the vanilla damage it grows with the attack charge. Thorns and sweeps get none.
     * @param event The attack.
     */
    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onPlayerMeleeHit(EntityDamageByEntityEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.ENTITY_ATTACK
                || !(event.getDamager() instanceof Player player)) {
            return;
        }
        lifecycle.provider().getSession(player.getUniqueId()).ifPresent(session -> {
            int strength = session.stats().getStrength();
            if (strength > 0) {
                event.setDamage(event.getDamage() + strength * player.getAttackCooldown());
            }
        });
    }

    private static boolean rollDodge(int agility) {
        double chance = Math.min(MAX_DODGE_CHANCE, agility * DODGE_CHANCE_PER_AGILITY);
        return ThreadLocalRandom.current().nextDouble() < chance;
    }
}
