package io.github.mcoriax.mcidentity.bukkit.visual;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.bukkit.MCIdentityPlugin;
import io.github.mcoriax.mcidentity.bukkit.listeners.utils.OnPlayerQuit;
import io.github.mcoriax.mcidentity.bukkit.util.PassiveExpService;
import io.github.mcoriax.mcidentity.common.MCIdentityManager;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import io.github.mcoriax.mcidentity.common.model.ProfessionProgressRecord;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerQuitEvent;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.UUID;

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
    private final Player player = mock(Player.class);

    @AfterEach
    void tearDown() {
        MCIdentityManager.clear();
    }

    private void join() {
        MCIdentityManager.cacheSession(new ActiveProfessionSession(playerUuid, "miner",
            new ProfessionProgressRecord(1, 0), new PlayerStatsRecord(0, 100, 200, 20, 0, 0, 0, 0, 0, 0),
            50, 100, 20));
    }

    private double health() {
        return MCIdentityManager.getSession(playerUuid).orElseThrow().currentHealth();
    }

    @Test
    void healsOncePerPeriodAndQuittingForgetsTheTimer() {
        when(player.getUniqueId()).thenReturn(playerUuid);
        when(player.getName()).thenReturn("Steve");
        when(player.spigot()).thenReturn(mock(Player.Spigot.class));
        PlatformScheduler scheduler = mock(PlatformScheduler.class);
        doAnswer(call -> {
            call.<Runnable>getArgument(1).run();
            return null;
        }).when(scheduler).runForEntity(any(), any());
        IdentityVisuals visuals = new IdentityVisuals(scheduler);
        MCIdentityPlugin plugin = mock(MCIdentityPlugin.class);
        when(plugin.visuals()).thenReturn(visuals);
        when(plugin.passiveExp()).thenReturn(new PassiveExpService(plugin));

        join();
        visuals.update(player);
        assertEquals(52, health());
        visuals.update(player);
        assertEquals(52, health());

        OnPlayerQuit.execute(plugin, new PlayerQuitEvent(player, ""));
        join();
        visuals.update(player);
        assertEquals(52, health());
    }
}
