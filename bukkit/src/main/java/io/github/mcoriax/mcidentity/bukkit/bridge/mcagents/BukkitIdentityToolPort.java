package io.github.mcoriax.mcidentity.bukkit.bridge.mcagents;

import org.bukkit.entity.Player;
import io.github.mcoriax.mcidentity.bukkit.key.KeyGiving;
import io.github.mcoriax.mcidentity.bukkit.key.KeyWearing;
import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.api.model.IdentitySession;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import io.github.mcoriax.mcidentity.tools.IdentitySnapshot;
import io.github.mcoriax.mcidentity.tools.IdentityToolPort;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Serves the identity tools from the RAM session cache.
 *
 * <p>Every read goes through {@link MCIdentityProvider}, whose RAM sessions are
 * concurrent and safe to read from any thread, so a tool call never reaches the
 * database and never blocks. The only server call is the online lookup, which
 * resolves the player by UUID and reads nothing from the entity, so it is safe
 * off the entity's owning thread on Folia as well.</p>
 */
public final class BukkitIdentityToolPort implements IdentityToolPort {

    /**
     * Schedules and moves the key items.
     */
    private final MCIdentityLifecycle lifecycle;

    /**
     * The owning plugin; the port answers nothing once it is disabled.
     */
    private final Plugin plugin;

    /**
     * The provider the sessions are read from.
     */
    private final MCIdentityProvider provider;

    /**
     * Creates the port.
     * @param lifecycle The running plugin.
     */
    public BukkitIdentityToolPort(MCIdentityLifecycle lifecycle) {
        this.lifecycle = lifecycle;
        this.plugin = lifecycle.plugin();
        this.provider = lifecycle.provider();
    }

    @Override
    public CompletableFuture<Boolean> isOnlinePlayer(UUID playerUuid) {
        if (playerUuid == null || !plugin.isEnabled()) {
            return CompletableFuture.completedFuture(false);
        }
        return CompletableFuture.completedFuture(Bukkit.getPlayer(playerUuid) != null);
    }

    @Override
    public CompletableFuture<Optional<IdentitySnapshot>> activeIdentity(UUID playerUuid) {
        if (playerUuid == null || !plugin.isEnabled()) {
            return CompletableFuture.completedFuture(Optional.empty());
        }
        return CompletableFuture.completedFuture(provider.getSession(playerUuid).map(this::snapshot));
    }

    /**
     * Copies a cached session into plain data.
     * @param session The cached session.
     * @return The snapshot.
     */
    @Override
    public CompletableFuture<Void> unwearKey(UUID playerUuid) {
        Player player = Bukkit.getPlayer(playerUuid);
        if (player != null && plugin.isEnabled()) {
            lifecycle.scheduler().runForEntity(player, () -> new KeyWearing(lifecycle).unwear(player));
        }
        return CompletableFuture.completedFuture(null);
    }

    @Override
    public CompletableFuture<Boolean> giveKeys(String playerName, int amount) {
        Player player = Bukkit.getPlayerExact(playerName);
        if (player == null || !plugin.isEnabled()) {
            return CompletableFuture.completedFuture(false);
        }
        return new KeyGiving(lifecycle).give(player, amount).thenApply(done -> true);
    }

    @Override
    public CompletableFuture<Void> setDropOnDeath(boolean enabled) {
        return provider.setDropOnDeath(enabled);
    }

    private IdentitySnapshot snapshot(IdentitySession session) {
        PlayerStats stats = session.stats();
        return new IdentitySnapshot(
            stats.getStatPoints(),
            stats(stats),
            session.currentHealth(),
            session.currentEnergy(),
            session.currentFood());
    }

    /**
     * Lists the player's stats by display name, in the order the plugin shows them.
     * @param stats The stats.
     * @return The stats by name.
     */
    private static Map<String, Integer> stats(PlayerStats stats) {
        Map<String, Integer> named = new LinkedHashMap<>();
        named.put("Health", stats.getHealth());
        named.put("Energy", stats.getEnergy());
        named.put("Strength", stats.getStrength());
        named.put("Defense", stats.getDefense());
        named.put("Wisdom", stats.getWisdom());
        named.put("Luck", stats.getLuck());
        named.put("Agility", stats.getAgility());
        named.put("Resilience", stats.getResilience());
        named.put("Food", stats.getFood());
        return named;
    }
}
