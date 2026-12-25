package io.github.mcoriax.mcidentity.bukkit.listeners;

import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.bukkit.util.CooldownTracker;
import io.github.mcoriax.mcidentity.bukkit.util.ExpAction;
import io.github.mcoriax.mcidentity.bukkit.util.ExperienceManager;
import io.github.mcoriax.mcidentity.bukkit.util.FairFight;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTransformEvent;
import org.bukkit.event.player.PlayerQuitEvent;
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
 * attacker reward is granted. {@link FairFight} decides which opponents give EXP.</p>
 */
public class CombatExpListener implements Listener {

    /** Maximum dodge chance a player can reach regardless of agility. */
    private static final double MAX_DODGE_CHANCE = 0.30D;
    /** Dodge chance contributed by each point of agility. */
    private static final double DODGE_CHANCE_PER_AGILITY = 0.002D;

    private final MCIdentityLifecycle lifecycle;
    private final ExperienceManager exp;
    private final CooldownTracker shieldCooldown = new CooldownTracker(5_000L);

    /**
     * Creates the listener.
     * @param lifecycle The services of the running plugin.
     */
    public CombatExpListener(MCIdentityLifecycle lifecycle) {
        this.lifecycle = lifecycle;
        this.exp = lifecycle.experience();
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

        Optional<ActiveProfessionSession> optSession = lifecycle.provider().getSession(player.getUniqueId());
        if (optSession.isEmpty()) {
            return;
        }

        boolean fair = FairFight.pays(FairFight.attacker(event.getDamager()));
        // Shield block: vanilla already took the damage off, we only reward it.
        double blocked = -event.getDamage(EntityDamageEvent.DamageModifier.BLOCKING);
        if (blocked > 0) {
            if (fair && shieldCooldown.tryAcquire(player.getUniqueId())) {
                exp.awardExp(player, ExpAction.SHIELD_BLOCK, blocked);
            }
            return;
        }

        // Dodge: an agility based chance to fully avoid the incoming attack.
        int agility = optSession.get().stats().getAgility();
        if (agility > 0 && rollDodge(agility)) {
            event.setCancelled(true);
            if (fair) {
                exp.awardExp(player, ExpAction.DODGE_ACTION);
            }
            notifyDodge(player);
        }
    }

    /**
     * Adds the strength bonus to a direct melee hit, before the handlers that read the final damage.
     * Like the vanilla damage it grows with the attack charge. Thorns and sweeps get none.
     * @param event The entity damage by entity event.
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

    /**
     * Awards EXP for the damage a player dealt.
     * @param event The entity damage by entity event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerDealDamage(EntityDamageByEntityEvent event) {
        if (!FairFight.pays(event.getEntity())) {
            return;
        }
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
        if (killer != null && FairFight.pays(event.getEntity())) {
            exp.awardExp(killer, ExpAction.KILL_MOB, event.getEntity().getType().name().toLowerCase());
        }
    }

    /**
     * Remembers mobs from spawners and spawn eggs, which give no combat EXP.
     * @param event The creature spawn event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        switch (event.getSpawnReason()) {
            case SPAWNER, SPAWNER_EGG, DISPENSE_EGG -> FairFight.markFarmed(event.getEntity());
            default -> { }
        }
    }

    /**
     * Keeps the memory of a farmed mob when it turns into others, such as a slime that splits.
     * @param event The entity transform event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onTransform(EntityTransformEvent event) {
        if (FairFight.isFarmed(event.getEntity())) {
            event.getTransformedEntities().forEach(FairFight::markFarmed);
        }
    }

    /**
     * Clears tracked cooldown state when a player leaves the server.
     * @param event The player quit event.
     */
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        shieldCooldown.clear(event.getPlayer().getUniqueId());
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
        lifecycle.scheduler().runForEntity(player, () -> {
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
