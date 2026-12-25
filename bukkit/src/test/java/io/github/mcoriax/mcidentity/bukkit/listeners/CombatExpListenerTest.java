package io.github.mcoriax.mcidentity.bukkit.listeners;

import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.event.entity.EntityDamageEvent;
import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.bukkit.TestIdentity;
import io.github.mcoriax.mcidentity.bukkit.util.ExpAction;
import io.github.mcoriax.mcidentity.bukkit.util.ExperienceManager;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyDouble;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * The strength bonus of a melee hit, with the handlers run in the order the server runs them.
 */
class CombatExpListenerTest {

    private final UUID playerUuid = UUID.randomUUID();
    private final TestIdentity identity = new TestIdentity();
    private final Player player = mock(Player.class);
    private final ExperienceManager exp = mock(ExperienceManager.class);

    @Test
    void theStrengthBonusIsAddedBeforeOtherPluginsReadTheFinalDamage() throws Exception {
        when(player.getUniqueId()).thenReturn(playerUuid);
        identity.join(playerUuid, "miner", 1, 0, new PlayerStatsRecord(0, 100, 20, 20, 6, 0, 0, 0, 0, 0));
        AtomicReference<Double> damage = new AtomicReference<>(5.0);
        EntityDamageByEntityEvent event = mock(EntityDamageByEntityEvent.class);
        when(event.getDamager()).thenReturn(player);
        Zombie zombie = mock(Zombie.class);
        when(zombie.getPersistentDataContainer()).thenReturn(mock(PersistentDataContainer.class));
        when(event.getEntity()).thenReturn(zombie);
        when(event.getCause()).thenReturn(EntityDamageEvent.DamageCause.ENTITY_ATTACK);
        when(player.getAttackCooldown()).thenReturn(0.5f);
        when(event.getDamage()).thenAnswer(call -> damage.get());
        when(event.getFinalDamage()).thenAnswer(call -> damage.get());
        doAnswer(call -> {
            damage.set(call.getArgument(0));
            return null;
        }).when(event).setDamage(anyDouble());
        MCIdentityLifecycle lifecycle = mock(MCIdentityLifecycle.class);
        when(lifecycle.provider()).thenReturn(identity.provider);
        when(lifecycle.experience()).thenReturn(exp);
        CombatExpListener listener = new CombatExpListener(lifecycle);

        List<Method> handlers = Arrays.stream(CombatExpListener.class.getDeclaredMethods())
            .filter(method -> method.isAnnotationPresent(EventHandler.class))
            .filter(method -> method.getParameterTypes()[0] == EntityDamageByEntityEvent.class)
            .sorted(Comparator.comparing(method -> method.getAnnotation(EventHandler.class).priority()))
            .toList();
        double beforeMonitor = 0;
        for (Method handler : handlers) {
            handler.invoke(listener, event);
            if (handler.getAnnotation(EventHandler.class).priority() != EventPriority.MONITOR) {
                beforeMonitor = damage.get();
            }
        }

        assertEquals(8.0, beforeMonitor);
        assertEquals(8.0, damage.get());
        verify(exp).awardExp(player, ExpAction.DEAL_DAMAGE, 8.0);
    }
}
