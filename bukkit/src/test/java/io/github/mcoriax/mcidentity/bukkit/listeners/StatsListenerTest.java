package io.github.mcoriax.mcidentity.bukkit.listeners;

import io.github.mcoriax.mcidentity.bukkit.TestIdentity;
import io.github.mcoriax.mcidentity.bukkit.util.ExpAction;
import io.github.mcoriax.mcidentity.bukkit.util.ExperienceManager;
import io.github.mcoriax.mcidentity.bukkit.util.LiveValues;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityDamageEvent.DamageModifier;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent.RegainReason;
import org.bukkit.persistence.PersistentDataContainer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** The one health pool of a player: damage, armor, absorption, healing and what stays over a reconnect. */
@SuppressWarnings("deprecation")
class StatsListenerTest {

    private final UUID playerUuid = UUID.randomUUID();
    private final TestIdentity identity = new TestIdentity();
    private final Player player = mock(Player.class);
    private final ExperienceManager exp = mock(ExperienceManager.class);
    private final StatsListener listener = new StatsListener(identity.provider, exp);

    @BeforeEach
    void join() {
        when(player.getUniqueId()).thenReturn(playerUuid);
        when(player.getHealth()).thenReturn(20.0);
        when(player.getMaxHealth()).thenReturn(20.0);
        identity.join(playerUuid, "miner", 1, 0, new PlayerStatsRecord(0, 100, 200, 20, 0, 0, 0, 0, 0, 0));
    }

    private double health() {
        return identity.provider.getSession(playerUuid).orElseThrow().currentHealth();
    }

    /** A hit where armor takes 4 and absorption hearts take some more. */
    private Map<DamageModifier, Double> hit(DamageCause cause, double base, double absorbed) {
        Map<DamageModifier, Double> parts = new HashMap<>(Map.of(DamageModifier.BASE, base,
            DamageModifier.ARMOR, -4.0, DamageModifier.ABSORPTION, -absorbed));
        EntityDamageEvent event = mock(EntityDamageEvent.class);
        when(event.getEntity()).thenReturn(player);
        when(event.getCause()).thenReturn(cause);
        when(event.getDamage(any(DamageModifier.class))).thenAnswer(call -> parts.get(call.<DamageModifier>getArgument(0)));
        when(event.getFinalDamage()).thenAnswer(call -> parts.values().stream().mapToDouble(Double::doubleValue).sum());
        doAnswer(call -> parts.put(call.getArgument(0), call.getArgument(1)))
            .when(event).setDamage(any(DamageModifier.class), anyDouble());
        listener.onEntityDamage(event);
        return parts;
    }

    private static double taken(Map<DamageModifier, Double> parts) {
        return parts.values().stream().mapToDouble(Double::doubleValue).sum();
    }

    @Test
    void theSessionTakesTheDamageAndTheServerUsesUpAbsorption() {
        Map<DamageModifier, Double> parts = hit(DamageCause.FALL, 50, 16);

        assertEquals(170, health());
        assertEquals(0, taken(parts));
        assertEquals(-16.0, parts.get(DamageModifier.ABSORPTION));
        verify(exp).awardExp(player, ExpAction.SURVIVE_FALL, 30.0);
        verify(exp, never()).awardExp(any(), org.mockito.ArgumentMatchers.eq(ExpAction.RECEIVE_DAMAGE), anyDouble());
    }

    @Test
    void damageAboveTheHealthThatIsLeftKills() {
        identity.provider.updateHealth(playerUuid, 10);

        Map<DamageModifier, Double> parts = hit(DamageCause.FALL, 14, 0);

        assertEquals(0, health());
        assertTrue(taken(parts) > player.getHealth());
        verify(exp, never()).awardExp(any(), anyString(), anyDouble());
    }

    @Test
    void healingGoesToTheSessionButFoodDoesNotHeal() {
        identity.provider.updateHealth(playerUuid, 50);
        EntityRegainHealthEvent potion = new EntityRegainHealthEvent(player, 4, RegainReason.MAGIC);
        listener.onEntityRegainHealth(potion);
        assertTrue(potion.isCancelled());
        assertEquals(90, health());

        EntityRegainHealthEvent food = new EntityRegainHealthEvent(player, 4, RegainReason.SATIATED);
        listener.onEntityRegainHealth(food);
        assertTrue(food.isCancelled());
        assertEquals(90, health());
    }

    @Test
    void leavingAndJoiningDoesNotHeal() {
        Map<Object, Object> saved = new HashMap<>();
        PersistentDataContainer data = mock(PersistentDataContainer.class);
        when(player.getPersistentDataContainer()).thenReturn(data);
        doAnswer(call -> saved.put(call.getArgument(0), call.getArgument(2))).when(data).set(any(), any(), any());
        when(data.get(any(), any())).thenAnswer(call -> saved.get(call.getArgument(0)));
        // A player who was never here before starts full.
        assertEquals(200, identity.provider.loadSession(playerUuid, LiveValues.read(player)).join().orElseThrow().currentHealth());
        identity.provider.updateHealth(playerUuid, 30);
        identity.provider.updateFood(playerUuid, 7);

        LiveValues.save(player, identity.provider.getSession(playerUuid).orElseThrow());
        identity.provider.removeSession(playerUuid);
        identity.provider.loadSession(playerUuid, LiveValues.read(player)).join();

        assertEquals(30, health());
        assertEquals(7, identity.provider.getSession(playerUuid).orElseThrow().currentFood());
    }
}
