package io.github.mcoriax.mcidentity.bukkit;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentity.bukkit.visual.IdentityVisuals;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Work the provider asks for runs only for a player who is still online.
 */
class BukkitIdentityServerTest {

    private final UUID playerUuid = UUID.randomUUID();
    private final Player player = mock(Player.class);
    private final PlatformScheduler scheduler = mock(PlatformScheduler.class);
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
        IdentityVisuals visuals = mock(IdentityVisuals.class);
        when(lifecycle.visuals()).thenReturn(visuals);
        doAnswer(call -> {
            call.<Runnable>getArgument(1).run();
            return null;
        }).when(scheduler).runForEntity(any(), any());
    }

    @AfterEach
    void tearDown() {
        bukkit.close();
    }

    @Test
    void aDisplayChangeRedrawsOnlyAnOnlinePlayer() {
        when(player.isOnline()).thenReturn(true, false);
        IdentityVisuals visuals = lifecycle.visuals();

        server.displayChanged(playerUuid);
        server.displayChanged(playerUuid);

        verify(visuals, times(1)).update(player);
    }
}
