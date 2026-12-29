package io.github.mcoriax.mcidentity.bukkit.visual;

import org.bukkit.persistence.PersistentDataContainer;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentity.api.display.IdentityDisplay;
import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.bukkit.TestIdentity;
import io.github.mcoriax.mcidentity.bukkit.listeners.utils.OnPlayerQuit;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.BaseComponent;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerQuitEvent;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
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
        identity.join(playerUuid, new PlayerStatsRecord(0, 100, 200, 20, 0, 0, 0, 0, 0, 0));
        identity.provider.updateHealth(playerUuid, 50);
    }

    private double health() {
        return identity.provider.getSession(playerUuid).orElseThrow().currentHealth();
    }

    @Test
    void sendsOnlyWhatChanged() {
        when(player.getUniqueId()).thenReturn(playerUuid);
        when(player.getName()).thenReturn("Steve");
        when(player.getMaxHealth()).thenReturn(20.0);
        // The server gives a name back in another form than it was set.
        when(player.getDisplayName()).thenReturn("Steve");
        when(player.getPlayerListName()).thenReturn("Steve");
        Player.Spigot spigot = mock(Player.Spigot.class);
        when(player.spigot()).thenReturn(spigot);
        identity.provider.registerDisplay(new IdentityDisplay() {
            @Override
            public Optional<String> namePrefix(UUID player) {
                return Optional.of("[Tag]");
            }
        });
        IdentityVisuals visuals = new IdentityVisuals(identity.provider, directScheduler());
        identity.join(playerUuid, new PlayerStatsRecord(0, 100, 200, 20, 0, 0, 0, 0, 0, 0));

        for (int i = 0; i < 5; i++) {
            visuals.update(player);
        }
        verify(spigot, times(1)).sendMessage(any(ChatMessageType.class), any(BaseComponent[].class));
        verify(player, times(1)).setPlayerListName(any());
        verify(player, times(1)).setDisplayName(any());

        when(player.getPlayerListName()).thenReturn("another plugin");
        visuals.update(player);
        verify(player, times(2)).setPlayerListName(any());
    }

    private static PlatformScheduler directScheduler() {
        PlatformScheduler scheduler = mock(PlatformScheduler.class);
        doAnswer(call -> {
            call.<Runnable>getArgument(1).run();
            return null;
        }).when(scheduler).runForEntity(any(), any());
        return scheduler;
    }

    @Test
    void healsOncePerPeriodAndQuittingForgetsTheTimer() {
        when(player.getUniqueId()).thenReturn(playerUuid);
        when(player.getName()).thenReturn("Steve");
        when(player.getPersistentDataContainer()).thenReturn(mock(PersistentDataContainer.class));
        // A curse can take hearts off the bar.
        when(player.getMaxHealth()).thenReturn(16.0);
        when(player.spigot()).thenReturn(mock(Player.Spigot.class));
        IdentityVisuals visuals = new IdentityVisuals(identity.provider, directScheduler());
        MCIdentityLifecycle lifecycle = mock(MCIdentityLifecycle.class);
        when(lifecycle.provider()).thenReturn(identity.provider);
        when(lifecycle.visuals()).thenReturn(visuals);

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
        verify(player, never()).setHealth(12.0);

        OnPlayerQuit.execute(lifecycle, new PlayerQuitEvent(player, ""));
        join();
        visuals.update(player);
        assertEquals(52, health());
    }
}
