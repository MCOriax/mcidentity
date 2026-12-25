package io.github.mcoriax.mcidentity.bukkit.listeners;

import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.bukkit.util.ExpAction;
import io.github.mcoriax.mcidentity.bukkit.util.ExperienceManager;
import io.github.mcoriax.mcidentity.bukkit.util.FairFight;
import io.github.mcoriax.mcidentity.bukkit.util.LiveValues;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.FoodLevelChangeEvent;

import java.util.Optional;

/**
 * Keeps a player's health and food in the profession session, in place of the
 * vanilla health and hunger bars, which only show them.
 */
public class StatsListener implements Listener {

    private final MCIdentityProvider provider;
    private final ExperienceManager exp;

    /**
     * Creates the listener.
     * @param provider The provider.
     * @param exp Awards the EXP for damage taken.
     */
    public StatsListener(MCIdentityProvider provider, ExperienceManager exp) {
        this.provider = provider;
        this.exp = exp;
    }

    /**
     * Takes incoming damage from the cached health, which is the only health that
     * counts. The vanilla bar gets damage only when nothing is left, and then all of it.
     * @param event The damage event being handled.
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        Optional<ActiveProfessionSession> optSession = provider.getSession(player.getUniqueId());
        if (optSession.isEmpty()) {
            return;
        }

        ActiveProfessionSession session = optSession.get();
        // What is left after armor, effects and absorption hearts, which the server takes off itself.
        double damage = event.getFinalDamage();
        double left = LiveValues.healthOf(player, session) - damage;
        boolean survived = left > 0;
        provider.updateHealth(player.getUniqueId(), Math.max(0, left));

        // The session took the damage. Only the base changes, so the server still uses up absorption
        // hearts, and armor does not count twice.
        double vanillaDamage = survived ? 0 : player.getHealth() + 1;
        event.setDamage(EntityDamageEvent.DamageModifier.BASE,
            event.getDamage(EntityDamageEvent.DamageModifier.BASE) + vanillaDamage - damage);

        awardDamage(player, event, damage, survived);
    }

    /** Awards the actions about damage here, where the damage is still known. */
    private void awardDamage(Player player, EntityDamageEvent event, double damage, boolean survived) {
        if (event instanceof EntityDamageByEntityEvent attack && FairFight.pays(FairFight.attacker(attack.getDamager()))) {
            exp.awardExp(player, ExpAction.RECEIVE_DAMAGE, damage);
        }
        if (survived) {
            switch (event.getCause()) {
                case FALL -> exp.awardExp(player, ExpAction.SURVIVE_FALL, damage);
                case BLOCK_EXPLOSION, ENTITY_EXPLOSION -> exp.awardExp(player, ExpAction.SURVIVE_EXPLOSION, damage);
                default -> { }
            }
        }
    }

    /**
     * Puts healing into the cached health instead of the vanilla bar, which only shows it. A full
     * bar of healing is all of the player's health. Food does not heal.
     * @param event The regain-health event being handled.
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityRegainHealth(EntityRegainHealthEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        provider.getSession(player.getUniqueId()).ifPresent(session -> {
            event.setCancelled(true);
            EntityRegainHealthEvent.RegainReason reason = event.getRegainReason();
            if (reason != EntityRegainHealthEvent.RegainReason.SATIATED
                    && reason != EntityRegainHealthEvent.RegainReason.REGEN) {
                double max = session.stats().getHealth();
                double healed = event.getAmount() / LiveValues.maxHealthBar(player) * max;
                provider.updateHealth(player.getUniqueId(), Math.min(max, LiveValues.healthOf(player, session) + healed));
            }
        });
    }

    /**
     * Mirrors a food level change onto the worn profession's cached food stat.
     * @param event The food level change event being handled.
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onFoodLevelChange(FoodLevelChangeEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        provider.getSession(player.getUniqueId()).ifPresent(session -> {
            int oldLevel = player.getFoodLevel();
            int newLevel = event.getFoodLevel();
            int delta = newLevel - oldLevel;

            double maxFood = session.stats().getFood();
            double currentFood = session.currentFood();
            double updatedFood = Math.max(0, Math.min(maxFood, currentFood + delta));

            provider.updateFood(player.getUniqueId(), updatedFood);
            event.setCancelled(true);
        });
    }
}
