package io.github.mcoriax.mcidentity.bukkit;

import io.github.mcoriax.mcidentity.bukkit.profession.ProfessionWearing;
import io.github.mcoriax.mcidentity.common.IdentityServer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Does the server work of the provider: it finds the player and runs the work on their thread.
 */
final class BukkitIdentityServer implements IdentityServer {

    private final MCIdentityPlugin plugin;

    BukkitIdentityServer(MCIdentityPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public void registerProfessions(File folder) {
        new ProfessionConfigLoader(plugin.provider(), plugin.getLogger()).load(folder);
    }

    @Override
    public void awardExp(UUID playerUuid, String action) {
        onPlayer(playerUuid, player -> plugin.experience().awardExp(player, action));
    }

    @Override
    public void awardExp(UUID playerUuid, String action, String targetType) {
        onPlayer(playerUuid, player -> plugin.experience().awardExp(player, action, targetType));
    }

    @Override
    public void awardExp(UUID playerUuid, int exp) {
        onPlayer(playerUuid, player -> plugin.experience().awardExp(player, exp));
    }

    @Override
    public void professionChanged(UUID playerUuid) {
        onPlayer(playerUuid, player -> {
            ProfessionWearing.refresh(plugin, player);
            plugin.provider().startEffects(playerUuid);
        });
    }

    private void onPlayer(UUID playerUuid, Consumer<Player> work) {
        Player player = Bukkit.getPlayer(playerUuid);
        // A disabled plugin cannot schedule.
        if (player == null || !plugin.isEnabled()) {
            return;
        }
        plugin.scheduler().runForEntity(player, () -> {
            // A player who quit since then gets no effect that nothing would stop.
            if (player.isOnline()) {
                work.accept(player);
            }
        });
    }
}
