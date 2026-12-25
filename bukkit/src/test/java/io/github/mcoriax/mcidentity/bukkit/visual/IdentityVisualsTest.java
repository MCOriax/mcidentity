package io.github.mcoriax.mcidentity.bukkit.visual;

import org.bukkit.persistence.PersistentDataContainer;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.bukkit.TestIdentity;
import io.github.mcoriax.mcidentity.bukkit.listeners.utils.OnPlayerQuit;
import io.github.mcoriax.mcidentity.bukkit.util.PassiveExpService;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerQuitEvent;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * The five second healing timer, and that a player who left leaves none behind.
 */
class IdentityVisualsTest {

    private final UUID playerUuid = UUID.randomUUID();
    private final TestIdentity identity = new TestIdentity();
    private final Player player = mock(Player.class);

    private void join() {
        identity.join(playerUuid, "miner", 1, 0, new PlayerStatsRecord(0, 100, 200, 20, 0, 0, 0, 0, 0, 0));
        identity.provider.updateHealth(playerUuid, 50);
    }

    private double health() {
        return identity.provider.getSession(playerUuid).orElseThrow().currentHealth();
    }

    @Test
    void healsOncePerPeriodAndQuittingForgetsTheTimer() {
        when(player.getUniqueId()).thenReturn(playerUuid);
        when(player.getName()).thenReturn("Steve");
        when(player.getPersistentDataContainer()).thenReturn(mock(PersistentDataContainer.class));
        // A curse can take hearts off the bar.
        when(player.getMaxHealth()).thenReturn(16.0);
        when(player.spigot()).thenReturn(mock(Player.Spigot.class));
        PlatformScheduler scheduler = mock(PlatformScheduler.class);
        doAnswer(call -> {
            call.<Runnable>getArgument(1).run();
            return null;
        }).when(scheduler).runForEntity(any(), any());
        IdentityVisuals visuals = new IdentityVisuals(identity.provider, scheduler);
        MCIdentityLifecycle lifecycle = mock(MCIdentityLifecycle.class);
        when(lifecycle.provider()).thenReturn(identity.provider);
        when(lifecycle.visuals()).thenReturn(visuals);
        when(lifecycle.passiveExp()).thenReturn(new PassiveExpService(lifecycle));

        join();
        visuals.update(player);
        assertEquals(52, health());
        visuals.update(player);
        assertEquals(52, health());

        // A session without health while the player lives takes it from the bar, never from the regeneration.
        when(player.getHealth()).thenReturn(12.0);
        identity.provider.updateHealth(playerUuid, 0);
        visuals.update(player);
        assertEquals(150, health());
        verify(player, atLeastOnce()).setHealth(12.0);

        OnPlayerQuit.execute(lifecycle, new PlayerQuitEvent(player, ""));
        join();
        visuals.update(player);
        assertEquals(52, health());
    }
}
