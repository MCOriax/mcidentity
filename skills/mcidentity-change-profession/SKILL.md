---
name: mcidentity-change-profession
description: Lets another plugin put a player into a MCIdentity profession or take them out of it, with or without the cooldown. Use it when a quest, a shop or an admin command of your plugin decides what a player wears.
metadata:
  tags: agents/skill plugin/mcidentity
  updated: "2026-12-24"
---

# Change the Profession of a Player

Sets the profession of a player from code. Players who only use the menu or the command need nothing of this.

## When to Use

- A quest or a shop gives the player a new profession.
- Your admin command changes the profession of a player who can be offline.

Not for giving a level or EXP.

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
       compileOnly 'io.github.mcoriax:mcidentity-api:7.1.0'
       compileOnly 'io.github.mcoriax:mcidentity-common:7.1.0'
   }
   ```

   Never shade them into your jar.

## Steps

1. Add this class:

   ```java
   package com.example.myplugin;

   import io.github.mcoriax.mcidentity.api.model.ActionType;
   import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
   import org.bukkit.Bukkit;

   import java.util.UUID;
   import java.util.concurrent.CompletableFuture;

   /** Changes professions. The only class of this plugin that names MCIdentity. */
   public final class ProfessionChange {

       private ProfessionChange() {
       }

       /** MCIdentity, or null on a server without it. */
       private static MCIdentityProvider provider() {
           return Bukkit.getPluginManager().isPluginEnabled("MCIdentity")
               ? Bukkit.getServicesManager().load(MCIdentityProvider.class)
               : null;
       }

       /**
        * Puts a profession on.
        * @return the reason why it did not work, or null when it worked
        */
       public static CompletableFuture<String> wear(UUID player, String code) {
           MCIdentityProvider provider = provider();
           if (provider == null) {
               return CompletableFuture.completedFuture("This server has no professions.");
           }
           if (!provider.hasProfession(code)) {
               return CompletableFuture.completedFuture("There is no profession " + code + ".");
           }
           if (provider.isOnSwapCooldown(player)) {
               String wait = provider.formatTime(provider.getRemainingSwapCooldownMillis(player));
               return CompletableFuture.completedFuture("Wait " + wait + ".");
           }
           provider.setSwapCooldown(player);
           return provider.setActiveProfession(player, code)
               .thenCompose(done -> provider.logAction(player, code, ActionType.EQUIP))
               .thenApply(done -> null);
       }

       /** Takes the profession off. The player is then in the base profession "player". */
       public static CompletableFuture<Void> takeOff(UUID player) {
           MCIdentityProvider provider = provider();
           return provider == null ? CompletableFuture.completedFuture(null) : provider.clearActiveProfession(player);
       }
   }
   ```

   Only this class names MCIdentity. The check of the plugin comes first, because the classes of MCIdentity do not exist on a server without it.

2. Check your own rules before you call `wear`. `setActiveProfession` does what you say: it checks no permission and no cooldown, fires no event, and also stores a code that does not exist. The class above checks the code and the cooldown for you.

3. Leave out the lines with the cooldown when your change must always work. To let a player change again at once, call `clearSwapCooldown(player)`.

## Functions

| Function of `MCIdentityProvider` | What it does |
|---|---|
| `CompletableFuture<Void> setActiveProfession(UUID, String code)` | Stores the profession. An online player wears it at once, and its effects start. |
| `CompletableFuture<Void> clearActiveProfession(UUID)` | The same with the base profession `player` |
| `CompletableFuture<Void> logAction(UUID, String code, ActionType)` | Adds an entry to the stored log: `ActionType.EQUIP` or `ActionType.UNEQUIP` |
| `boolean isOnSwapCooldown(UUID)`, `long getRemainingSwapCooldownMillis(UUID)` | Whether and how long the player has to wait. The time is `profession_swap_cooldown` of the server; 0 means never. |
| `void setSwapCooldown(UUID)`, `void clearSwapCooldown(UUID)` | Starts or ends the wait |
| `String formatTime(long millis)` | Text such as `2m 5s` |

- A player keeps the level and the EXP of every profession. They go on where they stopped.
- Every function can be called from any thread, for online and offline players.
- A storage failure is logged by MCIdentity, and the future still completes. An online player then wears the profession until they quit.
- The futures complete on a storage thread. Before you touch the player there, go back to the thread of the player: `player.getScheduler().run(plugin, task -> ..., null)` on PaperMC and Folia, or `Bukkit.getScheduler().runTask(plugin, ...)` on SpigotMC. `player.sendMessage` works from any thread.

## Without the Plugin

`wear` returns a reason, and `takeOff` does nothing.

## Verification

1. Call `wear` for an online player with a code that exists. `/identity check` shows the new profession.
2. Call it with a code that does not exist. You get the reason, and nothing changes.
3. Set `profession_swap_cooldown: 5`, restart, and call it twice. The second call says how long to wait.
