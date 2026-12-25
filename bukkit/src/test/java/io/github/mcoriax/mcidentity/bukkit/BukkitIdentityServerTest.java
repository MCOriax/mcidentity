package io.github.mcoriax.mcidentity.bukkit;

import org.bukkit.inventory.InventoryView;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentity.bukkit.listeners.utils.OnPlayerDeath;
import io.github.mcoriax.mcidentity.bukkit.util.ExperienceManager;
import io.github.mcoriax.mcidentity.bukkit.visual.IdentityVisuals;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Work the provider asks for runs only for a player who is still online, and
 * effects come back after a death.
 */
class BukkitIdentityServerTest {

    private final UUID playerUuid = UUID.randomUUID();
    private final Player player = mock(Player.class);
    private final PlatformScheduler scheduler = mock(PlatformScheduler.class);
    private final ExperienceManager experience = mock(ExperienceManager.class);
    private final MCIdentityProvider provider = mock(MCIdentityProvider.class);
    private final MCIdentityLifecycle lifecycle = mock(MCIdentityLifecycle.class);
    private final BukkitIdentityServer server = new BukkitIdentityServer(lifecycle);
    private MockedStatic<Bukkit> bukkit;

    @BeforeEach
    void setUp() {
        bukkit = mockStatic(Bukkit.class);
        bukkit.when(() -> Bukkit.getPlayer(playerUuid)).thenReturn(player);
        when(player.getUniqueId()).thenReturn(playerUuid);
        JavaPlugin plugin = mock(JavaPlugin.class);
        when(lifecycle.plugin()).thenReturn(plugin);
        when(plugin.isEnabled()).thenReturn(true);
        when(lifecycle.scheduler()).thenReturn(scheduler);
        when(lifecycle.experience()).thenReturn(experience);
        when(lifecycle.provider()).thenReturn(provider);
        when(lifecycle.visuals()).thenReturn(mock(IdentityVisuals.class));
        doAnswer(call -> {
            call.<Runnable>getArgument(1).run();
            return null;
        }).when(scheduler).runForEntity(any(), any());
        doAnswer(call -> {
            call.<Runnable>getArgument(1).run();
            return null;
        }).when(scheduler).runForEntityLater(any(), any(), anyLong());
    }

    @AfterEach
    void tearDown() {
        bukkit.close();
    }

    @Test
    void anOnlinePlayerIsAwarded() {
        when(player.isOnline()).thenReturn(true);

        server.awardExp(playerUuid, "quest");
        server.awardExp(playerUuid, "quest", "dragon");
        server.awardExp(playerUuid, 5);
        server.awardExp(UUID.randomUUID(), 5);

        verify(experience).awardExp(player, "quest");
        verify(experience).awardExp(player, "quest", "dragon");
        verify(experience).awardExp(player, 5);
    }

    @Test
    void everyNewLevelIsToldToThePlayerAndTheEffects() {
        when(player.isOnline()).thenReturn(true);
        when(player.getOpenInventory()).thenReturn(mock(InventoryView.class));

        server.levelChanged(playerUuid, "miner", 1, 3);

        verify(player).sendMessage(contains("level 2!"));
        verify(player).sendMessage(contains("level 3!"));
        verify(provider).changeEffectLevel(playerUuid, "miner", 2);
        verify(provider).changeEffectLevel(playerUuid, "miner", 3);
    }

    @Test
    void aPlayerWhoQuitGetsNoEffects() {
        when(player.isOnline()).thenReturn(false);

        server.professionChanged(playerUuid);

        verify(provider, never()).startEffects(any());
    }

    @Test
    void effectsRestartOnceThePlayerIsAliveAgain() {
        when(player.isOnline()).thenReturn(true);
        when(player.isDead()).thenReturn(true, true, false);
        PlayerDeathEvent event = mock(PlayerDeathEvent.class);
        when(event.getEntity()).thenReturn(player);

        OnPlayerDeath.execute(lifecycle, event);

        verify(scheduler, times(3)).runForEntityLater(any(), any(), anyLong());
        verify(provider).startEffects(playerUuid);
    }
}
