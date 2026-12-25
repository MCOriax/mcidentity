package io.github.mcoriax.mcidentity.bukkit.listeners.utils;

import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.bukkit.util.LiveValues;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import io.github.mcoriax.mcidentity.common.BaseProfession;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;

import java.util.UUID;
import java.util.function.UnaryOperator;


/**
 * Loads a joining player's character: their stats, the profession they wear,
 * and its progress.
 */
public final class OnPlayerJoin {

    private static final String NOT_LOADED = ChatColor.RED + "Your profession data could not be loaded.";

    private OnPlayerJoin() {
    }

    /**
     * Handles the player join event. A first time player gets a stats row from
     * the base profession's starting stats; every player then loads their
     * session, wearing the base profession when none is stored.
     * @param lifecycle The services of the running plugin.
     * @param event The player join event.
     */
    public static void execute(MCIdentityLifecycle lifecycle, PlayerJoinEvent event) {
        Player player = event.getPlayer();
        MCIdentityProvider provider = lifecycle.provider();

        UUID playerUuid = player.getUniqueId();
        // A load that ended after the last quit may have left an old session behind.
        provider.removeSession(playerUuid);
        UnaryOperator<ActiveProfessionSession> liveValues = LiveValues.read(player);

        provider.createPlayer(playerUuid, PlayerStatsRecord.starting())
            .thenCompose(v -> provider.loadSession(playerUuid, liveValues))
            .thenAccept(optSession -> lifecycle.scheduler().runForEntity(player, () -> {
                if (optSession.isEmpty()) {
                    player.sendMessage(NOT_LOADED);
                    return;
                }
                String code = optSession.get().professionCode();
                player.sendMessage(BaseProfession.isBaseProfession(code)
                    ? ChatColor.GREEN + "You are playing as the base Player profession."
                    : ChatColor.GREEN + "You are wearing " + provider.getProfession(code).displayName() + ".");
            }, () -> {
                // Left before the load ended. Someone who is back again has their own load.
                if (Bukkit.getPlayer(playerUuid) == null) {
                    provider.removeSession(playerUuid);
                }
            }))
            .exceptionally(ex -> {
                lifecycle.plugin().getLogger().severe("Failed to load the profession data of " + player.getName() + ": " + ex.getMessage());
                lifecycle.scheduler().runForEntity(player, () -> player.sendMessage(NOT_LOADED));
                return null;
            });
    }
}
