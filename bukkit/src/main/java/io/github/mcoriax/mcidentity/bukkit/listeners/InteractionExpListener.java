package io.github.mcoriax.mcidentity.bukkit.listeners;

import io.github.mcoriax.mcidentity.bukkit.util.ExpAction;
import io.github.mcoriax.mcidentity.bukkit.util.ExperienceManager;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Biome;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.ThrownPotion;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityBreedEvent;
import org.bukkit.event.entity.EntityTameEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.projectiles.ProjectileSource;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Handles interaction and exploration related EXP actions:
 * {@code tame_animal}, {@code breed_animal}, {@code explore_biome} and {@code heal_target}.
 */
public class InteractionExpListener implements Listener {

    private static final NamespacedKey BIOMES = new NamespacedKey("mcidentity", "rewarded_biomes");

    private final MCIdentityProvider provider;
    private final ExperienceManager exp;

    /**
     * Biomes that already paid, by online player. The player's persistent data keeps them.
     */
    private final Map<UUID, Set<String>> visitedBiomes = new ConcurrentHashMap<>();

    /**
     * Creates the listener.
     * @param provider The provider.
     * @param exp Awards the EXP.
     */
    public InteractionExpListener(MCIdentityProvider provider, ExperienceManager exp) {
        this.provider = provider;
        this.exp = exp;
    }

    /**
     * Awards EXP when a player tames an animal.
     * @param event The entity tame event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityTame(EntityTameEvent event) {
        if (event.getOwner() instanceof Player player) {
            exp.awardExp(player, ExpAction.TAME_ANIMAL, event.getEntity().getType().name().toLowerCase());
        }
    }

    /**
     * Awards EXP when a player breeds two animals.
     * @param event The entity breed event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityBreed(EntityBreedEvent event) {
        if (event.getBreeder() instanceof Player player) {
            exp.awardExp(player, ExpAction.BREED_ANIMAL, event.getEntity().getType().name().toLowerCase());
        }
    }

    /**
     * Awards EXP when a player heals another entity with a splash potion.
     * @param event The potion splash event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPotionSplash(PotionSplashEvent event) {
        ThrownPotion potion = event.getPotion();
        ProjectileSource source = potion.getShooter();
        if (!(source instanceof Player player) || !containsHealingEffect(potion)) {
            return;
        }

        // Only reward if at least one entity other than the thrower is affected.
        boolean healedOther = false;
        for (LivingEntity affected : event.getAffectedEntities()) {
            if (!affected.getUniqueId().equals(player.getUniqueId())) {
                healedOther = true;
                break;
            }
        }

        if (healedOther) {
            exp.awardExp(player, ExpAction.HEAL_TARGET);
        }
    }

    /**
     * Awards EXP the first time a player enters a given biome.
     * @param event The player move event.
     */
    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {
        Location from = event.getFrom();
        Location to = event.getTo();
        if (to == null) {
            return;
        }

        // Cheap short-circuit: only react when the player crosses a block boundary.
        if (from.getBlockX() == to.getBlockX()
                && from.getBlockY() == to.getBlockY()
                && from.getBlockZ() == to.getBlockZ()) {
            return;
        }

        Player player = event.getPlayer();
        if (provider.getSession(player.getUniqueId()).isEmpty()) {
            return;
        }

        String biome = biomeName(to);
        Set<String> visited = visitedBiomes.computeIfAbsent(player.getUniqueId(), k -> readBiomes(player));
        if (!visited.contains(biome) && exp.awardExp(player, ExpAction.EXPLORE_BIOME, biome)) {
            visited.add(biome);
            player.getPersistentDataContainer().set(BIOMES, PersistentDataType.STRING, String.join(",", visited));
        }
    }

    private static Set<String> readBiomes(Player player) {
        String saved = player.getPersistentDataContainer().get(BIOMES, PersistentDataType.STRING);
        return new HashSet<>(saved == null ? List.of() : List.of(saved.split(",")));
    }

    /**
     * Clears tracked biome state when a player leaves the server.
     * @param event The player quit event.
     */
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        visitedBiomes.remove(event.getPlayer().getUniqueId());
    }

    /**
     * Determines whether a thrown potion carries a healing or regeneration effect.
     * @param potion The thrown potion.
     * @return true if the potion can heal entities.
     */
    private boolean containsHealingEffect(ThrownPotion potion) {
        for (PotionEffect effect : potion.getEffects()) {
            String key = effect.getType().getKey().getKey().toLowerCase();
            if (key.contains("heal") || key.equals("regeneration")) {
                return true;
            }
        }
        return false;
    }

    /**
     * Resolves the namespaced biome name for a location.
     * @param location The location.
     * @return The lowercase biome key (e.g. "plains").
     */
    private String biomeName(Location location) {
        Biome biome = location.getBlock().getBiome();
        return biome.getKey().getKey().toLowerCase();
    }
}
