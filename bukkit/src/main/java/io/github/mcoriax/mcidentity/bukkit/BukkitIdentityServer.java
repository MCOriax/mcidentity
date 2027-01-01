package io.github.mcoriax.mcidentity.bukkit;

import io.github.mcengine.mclibs.api.account.AccountInventories;
import io.github.mcengine.mclibs.bukkit.settings.PluginSettings;
import io.github.mcoriax.mcidentity.api.model.IdentityStorage;
import io.github.mcoriax.mcidentity.common.IdentityServer;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/**
 * Does the server work of the provider: it finds the player and runs the work on their thread.
 */
final class BukkitIdentityServer implements IdentityServer {

    private final MCIdentityLifecycle lifecycle;

    BukkitIdentityServer(MCIdentityLifecycle lifecycle) {
        this.lifecycle = lifecycle;
    }

    @Override
    public Optional<AccountInventories> accountInventories() {
        return Optional.ofNullable(lifecycle.plugin().getServer().getServicesManager().load(AccountInventories.class));
    }

    @Override
    public boolean isStorageEnabled(IdentityStorage storage) {
        return lifecycle.plugin().getConfig().getBoolean(setting(storage));
    }

    @Override
    public CompletableFuture<Void> setStorageEnabled(IdentityStorage storage, boolean enabled) {
        return PluginSettings.of(lifecycle.plugin().getName()).orElseThrow().change(setting(storage), enabled);
    }

    private static String setting(IdentityStorage storage) {
        return "identity." + storage.key();
    }

    @Override
    public void displayChanged(UUID playerUuid) {
        onPlayer(playerUuid, player -> lifecycle.visuals().update(player));
    }

    private void onPlayer(UUID playerUuid, Consumer<Player> work) {
        Player player = Bukkit.getPlayer(playerUuid);
        // A disabled plugin cannot schedule.
        if (player == null || !lifecycle.plugin().isEnabled()) {
            return;
        }
        lifecycle.scheduler().runForEntity(player, () -> {
            // A player who quit since then is left alone.
            if (player.isOnline()) {
                work.accept(player);
            }
        });
    }
}
