package io.github.mcoriax.mcidentity.bukkit;

import io.github.mcengine.mclibs.api.account.AccountInventories;
import io.github.mcengine.mclibs.bukkit.settings.PluginSettings;
import io.github.mcoriax.mcidentity.api.model.IdentityStorage;
import io.github.mcoriax.mcidentity.bukkit.commands.utils.OpenIdentityGui;
import io.github.mcoriax.mcidentity.bukkit.profession.ProfessionWearing;
import io.github.mcoriax.mcidentity.common.BaseProfession;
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
    public void registerProfessions(Map<String, ?> professions) {
        new ProfessionConfigLoader(lifecycle.provider(), lifecycle.plugin().getLogger()).load(professions);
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
    public void awardExp(UUID playerUuid, String action) {
        onPlayer(playerUuid, player -> lifecycle.experience().awardExp(player, action));
    }

    @Override
    public void awardExp(UUID playerUuid, String action, String targetType) {
        onPlayer(playerUuid, player -> lifecycle.experience().awardExp(player, action, targetType));
    }

    @Override
    public void awardExp(UUID playerUuid, int exp) {
        onPlayer(playerUuid, player -> lifecycle.experience().awardExp(player, exp));
    }

    @Override
    public void professionChanged(UUID playerUuid) {
        onPlayer(playerUuid, player -> {
            ProfessionWearing.refresh(lifecycle, player);
            lifecycle.provider().startEffects(playerUuid);
        });
    }

    @Override
    public void levelChanged(UUID playerUuid, String professionCode, int from, int to) {
        onPlayer(playerUuid, player -> {
            for (int level = from + 1; level <= to; level++) {
                player.sendMessage(ChatColor.GREEN + (BaseProfession.isBaseProfession(professionCode)
                    ? "Your base Player profession is now level " + level + "!"
                    : "Level Up! You are now level " + level + "!"));
                lifecycle.provider().changeEffectLevel(playerUuid, professionCode, level);
            }
            OpenIdentityGui.refresh(lifecycle, player);
        });
    }

    private void onPlayer(UUID playerUuid, Consumer<Player> work) {
        Player player = Bukkit.getPlayer(playerUuid);
        // A disabled plugin cannot schedule.
        if (player == null || !lifecycle.plugin().isEnabled()) {
            return;
        }
        lifecycle.scheduler().runForEntity(player, () -> {
            // A player who quit since then gets no effect that nothing would stop.
            if (player.isOnline()) {
                work.accept(player);
            }
        });
    }
}
