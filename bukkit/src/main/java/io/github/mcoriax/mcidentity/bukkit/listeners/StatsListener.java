package io.github.mcoriax.mcidentity.bukkit.listeners;

import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.bukkit.util.ExpAction;
import io.github.mcoriax.mcidentity.bukkit.util.ExperienceManager;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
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
     * Applies the worn profession's defense and resilience to incoming damage,
     * and keeps the cached health in step with the result.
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
        double damage = event.getFinalDamage();
        double currentHealth = session.currentHealth();

        // 1. Absorption (Must execute FIRST logic-wise)
        if (currentHealth >= damage) {
            provider.updateHealth(player.getUniqueId(), currentHealth - damage);
            event.setDamage(0);
        } else {
            double remainder = damage - currentHealth;
            provider.updateHealth(player.getUniqueId(), 0);
            event.setDamage(remainder);
        }

        // 2. EXP Gain (Customizable via config)
        exp.awardExp(player, ExpAction.RECEIVE_DAMAGE, damage);
    }

    /**
     * Caps healing at the worn profession's maximum health and caches the new value.
     * @param event The regain-health event being handled.
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityRegainHealth(EntityRegainHealthEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }

        // Cancel vanilla regeneration if player has an active profession
        if (provider.getSession(player.getUniqueId()).isPresent()) {
            EntityRegainHealthEvent.RegainReason reason = event.getRegainReason();
            if (reason == EntityRegainHealthEvent.RegainReason.SATIATED || 
                reason == EntityRegainHealthEvent.RegainReason.REGEN) {
                event.setCancelled(true);
            }
        }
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
