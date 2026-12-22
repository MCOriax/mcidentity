package io.github.mcoriax.mcidentity.bukkit.listeners;

import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.bukkit.MCIdentityPlugin;
import io.github.mcoriax.mcidentity.bukkit.util.ExpAction;
import io.github.mcoriax.mcidentity.bukkit.util.ExperienceManager;
import io.github.mcoriax.mcidentity.common.MCIdentityManager;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import io.github.mcoriax.mcidentity.common.model.ProfessionProgressRecord;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.junit.jupiter.api.AfterEach;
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
    private final Player player = mock(Player.class);
    private final ExperienceManager exp = mock(ExperienceManager.class);

    @AfterEach
    void tearDown() {
        MCIdentityManager.clear();
    }

    @Test
    void theStrengthBonusIsAddedBeforeOtherPluginsReadTheFinalDamage() throws Exception {
        when(player.getUniqueId()).thenReturn(playerUuid);
        MCIdentityManager.cacheSession(new ActiveProfessionSession(playerUuid, "miner",
            new ProfessionProgressRecord(1, 0), new PlayerStatsRecord(0, 100, 20, 20, 3, 0, 0, 0, 0, 0),
            20, 100, 20));
        AtomicReference<Double> damage = new AtomicReference<>(5.0);
        EntityDamageByEntityEvent event = mock(EntityDamageByEntityEvent.class);
        when(event.getDamager()).thenReturn(player);
        when(event.getEntity()).thenReturn(mock(Zombie.class));
        when(event.getDamage()).thenAnswer(call -> damage.get());
        when(event.getFinalDamage()).thenAnswer(call -> damage.get());
        doAnswer(call -> {
            damage.set(call.getArgument(0));
            return null;
        }).when(event).setDamage(anyDouble());
        MCIdentityPlugin plugin = mock(MCIdentityPlugin.class);
        when(plugin.experience()).thenReturn(exp);
        CombatExpListener listener = new CombatExpListener(plugin);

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
