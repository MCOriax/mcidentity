package io.github.mcoriax.mcidentity.bukkit.listeners.utils;

import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import io.github.mcoriax.mcidentity.common.BaseProfession;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerJoinEvent;


/**
 * Loads a joining player's character: their stats, the profession they wear,
 * and its progress.
 */
public final class OnPlayerJoin {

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

        provider.createPlayer(player.getUniqueId(), PlayerStatsRecord.starting())
            .thenCompose(v -> provider.loadSession(player.getUniqueId()))
            .thenAccept(optSession -> lifecycle.scheduler().runForEntity(player, () -> {
                if (optSession.isEmpty()) {
                    player.sendMessage(ChatColor.RED + "Your profession data could not be loaded.");
                    return;
                }
                String code = optSession.get().professionCode();
                player.sendMessage(BaseProfession.isBaseProfession(code)
                    ? ChatColor.GREEN + "You are playing as the base Player profession."
                    : ChatColor.GREEN + "You are wearing " + provider.getProfession(code).displayName() + ".");
            }))
            .exceptionally(ex -> {
                lifecycle.plugin().getLogger().severe("Failed to load the profession data of " + player.getName() + ": " + ex.getMessage());
                return null;
            });
    }
}
