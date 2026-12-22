package io.github.mcoriax.mcidentity.bukkit.listeners;

import io.github.mcoriax.mcidentity.bukkit.MCIdentityPlugin;
import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.bukkit.util.ExpAction;
import io.github.mcoriax.mcidentity.bukkit.util.ExperienceManager;
import io.github.mcoriax.mcidentity.common.MCIdentityManager;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.potion.PotionEffectType;

import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Handles combat and defense related EXP actions:
 * {@code deal_damage}, {@code deal_ranged_damage}, {@code critical_hit}, {@code kill_mob},
 * {@code shield_block} and {@code dodge_action}, and the strength and agility stats behind them.
 *
 * <p>The damage handlers listen to {@link EntityDamageByEntityEvent} so that the shield and
 * dodge mechanics only apply to genuine attacks (not fall or fire damage). The strength
 * bonus runs at {@code NORMAL} priority, the victim handler at {@code HIGH} and the
 * attacker reward at {@code MONITOR}, so a successful dodge cancels the event before any
 * attacker reward is granted.</p>
 */
public class CombatExpListener implements Listener {

    /** Maximum dodge chance a player can reach regardless of agility. */
    private static final double MAX_DODGE_CHANCE = 0.30D;
    /** Dodge chance contributed by each point of agility. */
    private static final double DODGE_CHANCE_PER_AGILITY = 0.002D;

    private final MCIdentityPlugin plugin;
    private final ExperienceManager exp;

    /**
     * Creates the listener.
     * @param plugin The plugin.
     */
    public CombatExpListener(MCIdentityPlugin plugin) {
        this.plugin = plugin;
        this.exp = plugin.experience();
    }

    /**
     * Resolves shield blocking and agility based dodges for the player being attacked.
     * @param event The entity damage by entity event.
     */
    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onPlayerTakeDamage(EntityDamageByEntityEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        Optional<ActiveProfessionSession> optSession = MCIdentityManager.getSession(player.getUniqueId());
        if (optSession.isEmpty()) {
            return;
        }

        // Shield block: vanilla already mitigates the damage, we only reward it.
        if (player.isBlocking()) {
            exp.awardExp(player, ExpAction.SHIELD_BLOCK, event.getDamage());
            return;
        }

        // Dodge: an agility based chance to fully avoid the incoming attack.
        int agility = optSession.get().stats().getAgility();
        if (agility > 0 && rollDodge(agility)) {
            event.setCancelled(true);
            exp.awardExp(player, ExpAction.DODGE_ACTION);
            notifyDodge(player);
        }
    }

    /**
     * Adds the strength bonus to a melee hit, before the handlers that read the final damage.
     * @param event The entity damage by entity event.
     */
    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onPlayerMeleeHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player player)) {
            return;
        }
        MCIdentityManager.getSession(player.getUniqueId()).ifPresent(session -> {
            int strength = session.stats().getStrength();
            if (strength > 0) {
                event.setDamage(event.getDamage() + strength);
            }
        });
    }

    /**
     * Awards EXP for the damage a player dealt.
     * @param event The entity damage by entity event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerDealDamage(EntityDamageByEntityEvent event) {
        // Ranged damage: the damager is a projectile shot by a player.
        if (event.getDamager() instanceof Projectile projectile) {
            if (projectile.getShooter() instanceof Player shooter) {
                exp.awardExp(shooter, ExpAction.DEAL_RANGED_DAMAGE, event.getFinalDamage());
            }
            return;
        }

        if (!(event.getDamager() instanceof Player player)) {
            return;
        }
        exp.awardExp(player, ExpAction.DEAL_DAMAGE, event.getFinalDamage());
        if (isCriticalHit(player)) {
            exp.awardExp(player, ExpAction.CRITICAL_HIT, event.getFinalDamage());
        }
    }

    /**
     * Awards EXP for a kill, by the kind of mob.
     * @param event The entity death event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDeath(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer != null) {
            exp.awardExp(killer, ExpAction.KILL_MOB, event.getEntity().getType().name().toLowerCase());
        }
    }

    /**
     * Rolls a dodge attempt based on the player's agility stat.
     * @param agility The agility value.
     * @return true if the dodge succeeds.
     */
    private boolean rollDodge(int agility) {
        double chance = Math.min(MAX_DODGE_CHANCE, agility * DODGE_CHANCE_PER_AGILITY);
        return ThreadLocalRandom.current().nextDouble() < chance;
    }

    /**
     * Sends a dodge notification to the player on the correct thread.
     * @param player The player who dodged.
     */
    private void notifyDodge(Player player) {
        plugin.scheduler().runForEntity(player, () -> {
            player.sendMessage(ChatColor.AQUA + "You dodged the attack!");
        });
    }

    /**
     * Approximates the vanilla critical-hit condition for a melee attack.
     * @param player The attacking player.
     * @return true if the hit qualifies as a critical hit.
     */
    private boolean isCriticalHit(Player player) {
        return player.getFallDistance() > 0.0F
                && !player.isOnGround()
                && !player.isSprinting()
                && player.getVehicle() == null
                && !player.hasPotionEffect(PotionEffectType.BLINDNESS);
    }
}
