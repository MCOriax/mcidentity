---
name: mcidentity-read-stats
description: Lets another plugin read the stats, health and energy that MCIdentity keeps for a player. Use it when an item, a skill or a scoreboard of your plugin depends on these numbers.
metadata:
  tags: agents/skill plugin/mcidentity
  updated: "2026-12-25"
---

# Read the Level and Stats of a Player

Reads the numbers of a player: from RAM while they are online, from storage when they are not.

## When to Use

- An item needs a level, such as level 20.
- Your damage or your scoreboard uses strength, energy or another stat.

Not for changing the numbers.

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
       compileOnly 'io.github.mcoriax:mcidentity-api:10.0.0'
       compileOnly 'io.github.mcoriax:mcidentity-common:10.0.0'
   }
   ```

   Never shade them into your jar.

## Steps

1. Add this class:

   ```java
   package com.example.myplugin;

   import io.github.mcoriax.mcidentity.api.model.IdentitySession;
   import io.github.mcoriax.mcidentity.api.model.PlayerStats;
      import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
   import org.bukkit.Bukkit;

   import java.util.Optional;
   import java.util.UUID;
   import java.util.concurrent.CompletableFuture;

   /** Reads levels and stats. The only class of this plugin that names MCIdentity. */
   public final class IdentityStats {

       private IdentityStats() {
       }

       /** MCIdentity, or null on a server without it. */
       private static MCIdentityProvider provider() {
           return Bukkit.getPluginManager().isPluginEnabled("MCIdentity")
               ? Bukkit.getServicesManager().load(MCIdentityProvider.class)
               : null;
       }

       private static Optional<IdentitySession> session(UUID player) {
           MCIdentityProvider provider = provider();
           return provider == null ? Optional.empty() : provider.getSession(player);
       }

       /** The strength of an online player, or 0. */
       public static int strength(UUID player) {
           return session(player).map(session -> session.stats().getStrength()).orElse(0);
       }

       /** The energy an online player has now, or 0. The maximum is stats().getEnergy(). */
       public static double energy(UUID player) {
           return session(player).map(IdentitySession::currentEnergy).orElse(0.0);
       }

       /** All stats of a player who can be offline. */
       public static CompletableFuture<Optional<PlayerStats>> storedStats(UUID player) {
           MCIdentityProvider provider = provider();
           return provider == null ? CompletableFuture.completedFuture(Optional.empty())
               : provider.getStats(player);
       }
   }
   ```

   Only this class names MCIdentity. The check of the plugin comes first, because the classes of MCIdentity do not exist on a server without it.

2. Use it: `if (IdentityStats.strength(player.getUniqueId()) < 20) { ... }`

## Functions

| Function of `MCIdentityProvider` | Result |
|---|---|
| `Optional<IdentitySession> getSession(UUID)` | Everything about an online player, from RAM. Empty when they are offline, still loading or wear no key. |
| `CompletableFuture<Optional<PlayerStats>> getStats(UUID)` | All stats, from storage. Empty when they wear no key. |
| `CompletableFuture<Integer> getStat(UUID, String name)` | One stat, from storage. 0 when it is unknown. |

| Model | Values |
|---|---|
| `IdentitySession` | `playerUuid()`, `keyUuid()`, `stats()`, `currentHealth()`, `currentEnergy()`, `currentFood()` |
| `PlayerStats` | `getStatPoints()`, `getEnergy()`, `getHealth()`, `getFood()`, `getStrength()`, `getDefense()`, `getWisdom()`, `getLuck()`, `getAgility()`, `getResilience()` |

- A session is a copy of one moment. Ask again each time instead of keeping it.
- Stats belong to the identity key a player wears. Without a key there is no session and `getStats` is empty. `isLoaded(UUID)` says whether an online player is loaded, with or without a key.
- Levels and professions belong to the add-on MCIdentityProfessions.
- `getHealth()`, `getEnergy()` and `getFood()` are the maximum; the `current` values are what the player has now. `player.getHealth()` of Bukkit only shows the share of it as 0 to 20.

## Failures and Threads

- Every function can be called from any thread.
- A storage failure is logged by MCIdentity, and the future completes with the error. An empty result only means that nothing is stored.
- The futures complete on a storage thread. Before you touch the player there, go back to the thread of the player: `player.getScheduler().run(plugin, task -> ..., null)` on PaperMC and Folia, or `Bukkit.getScheduler().runTask(plugin, ...)` on SpigotMC.

## Without the Plugin

Stats are 0, and no error is shown.

## Verification

1. Run `/identity check` and compare its strength with yours.
2. Spend a point with `/identity stats add strength 1`. Your value is one higher a moment later.
3. Start the server without MCIdentity. Your plugin starts without an error.
