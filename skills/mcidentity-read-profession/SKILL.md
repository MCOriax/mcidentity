---
name: mcidentity-read-profession
description: Lets another plugin read which MCIdentity profession a player wears and which professions the server has. Use it when an item, a door or a menu of your plugin depends on the profession of the player.
metadata:
  tags: agents/skill plugin/mcidentity
  updated: "2026-12-24"
---

# Read the Profession of a Player

Asks MCIdentity which profession a player wears, and what a profession is called.

## When to Use

- Something in your plugin is only for one profession, such as a chest for miners.
- You show the profession of a player, or a list of all professions.

Not for the level or the stats of a player.

## Prerequisites

- MCIdentity 7.0.0 or newer and its required plugin MCLibs on the server, with `enable: true` in `plugins/MCIdentity/config.yml`.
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
       compileOnly 'io.github.mcoriax:mcidentity-api:7.0.0'
       compileOnly 'io.github.mcoriax:mcidentity-common:7.0.0'
   }
   ```

   Never shade them into your jar.

## Steps

1. Add this class. `Mcidentity` needs no setup, and every method can be called from any thread.

   ```java
   package com.example.myplugin;

   import io.github.mcoriax.mcidentity.api.model.ProfessionDefinition;
   import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
   import org.bukkit.Bukkit;

   import java.util.List;
   import java.util.Optional;
   import java.util.UUID;
   import java.util.concurrent.CompletableFuture;

   /** Reads professions. The only class of this plugin that names MCIdentity. */
   public final class Professions {

       private Professions() {
       }

       /** MCIdentity, or null on a server without it. */
       private static MCIdentityProvider provider() {
           return Bukkit.getPluginManager().isPluginEnabled("MCIdentity")
               ? Bukkit.getServicesManager().load(MCIdentityProvider.class)
               : null;
       }

       /** Checks what an online player wears. False while the player is still loading. */
       public static boolean wears(UUID player, String code) {
           MCIdentityProvider provider = provider();
           return provider != null
               && provider.getActiveProfession(player).filter(code::equalsIgnoreCase).isPresent();
       }

       /** The name to show for an online player, such as "Miner". */
       public static Optional<String> displayName(UUID player) {
           MCIdentityProvider provider = provider();
           return provider == null ? Optional.empty()
               : provider.getActiveProfession(player).map(code -> provider.getProfession(code).displayName());
       }

       /** The code an offline player wears, read from storage. */
       public static CompletableFuture<Optional<String>> stored(UUID player) {
           MCIdentityProvider provider = provider();
           return provider == null ? CompletableFuture.completedFuture(Optional.empty())
               : provider.loadActiveProfession(player);
       }

       /** The codes of all professions of the server. */
       public static List<String> codes() {
           MCIdentityProvider provider = provider();
           return provider == null ? List.of()
               : provider.getProfessions().stream().map(ProfessionDefinition::code).toList();
       }
   }
   ```

   Only this class names MCIdentity. The check of the plugin comes first, because the classes of MCIdentity do not exist on a server without it.

2. Deny when you are not sure:

   ```java
   if (!Professions.wears(player.getUniqueId(), "miner")) {
       player.sendMessage("Only a miner can open this.");
       return;
   }
   ```

3. Read it again each time. A player can change the profession at any moment, so do not store it.

## Functions

| Function of `MCIdentityProvider` | Result |
|---|---|
| `Optional<String> getActiveProfession(UUID)` | The code an online player wears, from RAM. `player` when they wear none. Empty when they are offline or still loading. |
| `CompletableFuture<Optional<String>> loadActiveProfession(UUID)` | The same from storage, for offline players. Empty when they never joined. |
| `boolean hasProfession(String code)` | Whether a profession with this code is registered |
| `ProfessionDefinition getProfession(String code)` | The profession. For a code that is not registered, one with default values, never null. |
| `List<ProfessionDefinition> getProfessions()` | All of them: `player` first, then by code |

`ProfessionDefinition` is a record: `code()`, `displayName()`, `maxLevel()`, `expPerLevel()`, `baseStats()`, `statsRandom()`, `skins()`, `expActions()`, `effects()`. Codes are in lower case.

## Failures and Threads

- A storage failure is logged by MCIdentity, and the future completes with an empty result.
- The future completes on a storage thread. Before you touch the player there, go back to the thread of the player: `player.getScheduler().run(plugin, task -> ..., null)` on PaperMC and Folia, or `Bukkit.getScheduler().runTask(plugin, ...)` on SpigotMC.

## Without the Plugin

`wears` returns false, so things for one profession stay closed. If your plugin must stay open without MCIdentity, return true when `provider()` is null.

## Verification

1. Start a server without MCIdentity. Your plugin starts without an error, and the check says no.
2. Add MCIdentity and a profession with the code `miner`. Run `/identity wear miner`. The check says yes.
3. Run `/identity unwear`. The check says no again.
