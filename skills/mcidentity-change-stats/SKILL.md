---
name: mcidentity-change-stats
description: Lets another plugin raise, lower or replace the stats and stat points that MCIdentity keeps for a player. Use it when a potion, a shop or a quest of your plugin changes strength, health or another stat for good.
metadata:
  tags: agents/skill plugin/mcidentity
  updated: "2026-12-25"
---

# Change the Stats of a Player

Changes stats and stat points from code. The change is stored and stays.

## When to Use

- A reward gives strength, more maximum health or free stat points.
- Your plugin resets the stats of a player.

Not for healing a player, and not for a bonus that ends: nothing takes it back when the server stops.

## Prerequisites

- MCIdentity 10.0.0 or newer and its required plugin MCLibs on the server.
- Java 25.
- The `plugin.yml` of your plugin has `softdepend: [MCIdentity]`, so MCIdentity starts first when the server has it.
- Your `build.gradle` has the libraries. The credentials are a GitHub user name and a token with `read:packages`, in the environment variables `GITHUB_ACTOR` and `GITHUB_TOKEN`:

   ```groovy
   repositories {
       maven {
           url = 'https://maven.pkg.github.com/MCOriax/mcidentity'
           credentials {
               username = System.getenv('GITHUB_ACTOR')
               password = System.getenv('GITHUB_TOKEN')
           }
       }
   }

   dependencies {
       compileOnly 'io.github.mcoriax:mcidentity-api:10.0.1'
       compileOnly 'io.github.mcoriax:mcidentity-common:10.0.1'
   }
   ```

   Never shade them into your jar.

## Steps

1. Add this class:

   ```java
   package com.example.myplugin;

   import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
   import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
   import org.bukkit.Bukkit;

   import java.util.Map;
   import java.util.Optional;
   import java.util.UUID;
   import java.util.concurrent.CompletableFuture;

   /** Changes stats. The only class of this plugin that names MCIdentity. */
   public final class StatChange {

       private StatChange() {
       }

       /** MCIdentity, or null on a server without it. */
       private static MCIdentityProvider provider() {
           return Bukkit.getPluginManager().isPluginEnabled("MCIdentity")
               ? Bukkit.getServicesManager().load(MCIdentityProvider.class)
               : null;
       }

       /** Adds strength, for example 5. Use -5 to take it away. */
       public static CompletableFuture<Void> addStrength(UUID player, int amount) {
           MCIdentityProvider provider = provider();
           return provider == null ? CompletableFuture.completedFuture(null)
               : provider.addStat(player, "strength", amount);
       }

       /** Gives stat points that the player can spend. */
       public static CompletableFuture<Void> addStatPoints(UUID player, int points) {
           MCIdentityProvider provider = provider();
           return provider == null ? CompletableFuture.completedFuture(null)
               : provider.changeStats(player, Map.of("stat_points", points)).thenApply(stats -> null);
       }

       /** Trades 10 luck for 5 strength. False when the player has too little luck; nothing changes then. */
       public static CompletableFuture<Boolean> tradeLuck(UUID player) {
           MCIdentityProvider provider = provider();
           return provider == null ? CompletableFuture.completedFuture(false)
               : provider.changeStats(player, Map.of("luck", -10, "strength", 5)).thenApply(Optional::isPresent);
       }

       /** Puts every stat back to what a new player has. */
       public static CompletableFuture<Void> reset(UUID player) {
           MCIdentityProvider provider = provider();
           return provider == null ? CompletableFuture.completedFuture(null)
               : provider.updateStats(player, PlayerStatsRecord.starting());
       }
   }
   ```

   Only this class names MCIdentity. The check of the plugin comes first, because the classes of MCIdentity do not exist on a server without it.

2. Call it once for each reward: `StatChange.addStrength(player.getUniqueId(), 5);`

## Functions

| Function of `MCIdentityProvider` | What it does |
|---|---|
| `CompletableFuture<Void> addStat(UUID, String name, int amount)` | Adds to one stat. Costs no stat points. An unknown name changes nothing. |
| `CompletableFuture<Optional<PlayerStats>> changeStats(UUID, Map<String, Integer>)` | Adds to several stats at once, all or nothing. The name `stat_points` works too. Empty when a value would fall below 0 or the player never joined. An unknown name fails the future. |
| `CompletableFuture<Void> updateStats(UUID, PlayerStats)` | Replaces all stats and the stat points |
| `CompletableFuture<Optional<PlayerStats>> getStats(UUID)` | The stored stats, or empty when the player never joined |

- The names: `energy`, `health`, `food`, `strength`, `defense`, `wisdom`, `luck`, `agility`, `resilience`. `health`, `energy` and `food` are the maximum of the bars.
- `new PlayerStatsRecord(statPoints, energy, health, food, strength, defense, wisdom, luck, agility, resilience)` sets every value yourself.
- Prefer `addStat` for one stat and `changeStats` for more. `updateStats` writes all of them, so a change that happens between your read and your write is lost.
- `starting()` is 0 stat points, 100 energy, 20 health, 20 food and 0 of the rest.

## Failures and Threads

- Every function can be called from any thread, for online and offline players. An online player has the new stats as soon as the future completes.
- A storage failure is logged by MCIdentity, and the future completes with the error. Nothing was changed then.
- The futures complete on a storage thread. Before you touch the player there, go back to the thread of the player: `player.getScheduler().run(plugin, task -> ..., null)` on PaperMC and Folia, or `Bukkit.getScheduler().runTask(plugin, ...)` on SpigotMC.

## Without the Plugin

Nothing happens. If the player paid for the change, check that MCIdentity is enabled before you take the money.

## Verification

1. Note `Strength` in `/identity check`, call `addStrength` with 5, and look again. It is 5 higher.
2. Quit, join and look again. It is still there.
3. Start the server without MCIdentity. Your plugin starts without an error.
