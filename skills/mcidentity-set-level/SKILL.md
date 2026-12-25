---
name: mcidentity-set-level
description: Lets another plugin set the level and the EXP of a player in one MCIdentity profession. Use it when an admin command, an import or a reset of your plugin decides the level itself.
metadata:
  tags: agents/skill plugin/mcidentity
  updated: "2026-12-25"
---

# Set the Level of a Player

Writes the level and the EXP of one profession, for online and offline players.

## When to Use

- An admin command sets or resets a level.
- You move levels from another plugin into MCIdentity.

Not for rewards. A set level gives no stat points and no message, while earned EXP gives both.

## Prerequisites

- MCIdentity 7.0.0 or newer and its required plugin MCLibs on the server.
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
       compileOnly 'io.github.mcoriax:mcidentity-api:7.4.0'
       compileOnly 'io.github.mcoriax:mcidentity-common:7.4.0'
   }
   ```

   Never shade them into your jar.

## Steps

1. Add this class:

   ```java
   package com.example.myplugin;

   import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
   import io.github.mcoriax.mcidentity.common.model.ProfessionProgressRecord;
   import org.bukkit.Bukkit;

   import java.util.UUID;
   import java.util.concurrent.CompletableFuture;

   /** Sets levels. The only class of this plugin that names MCIdentity. */
   public final class ProfessionLevel {

       private ProfessionLevel() {
       }

       /** MCIdentity, or null on a server without it. */
       private static MCIdentityProvider provider() {
           return Bukkit.getPluginManager().isPluginEnabled("MCIdentity")
               ? Bukkit.getServicesManager().load(MCIdentityProvider.class)
               : null;
       }

       /**
        * Sets the level of a player in one profession, with 0 EXP.
        * @return true when the profession exists; the level is kept from 1 to its maximum
        */
       public static CompletableFuture<Boolean> set(UUID player, String code, int level) {
           MCIdentityProvider provider = provider();
           if (provider == null || !provider.hasProfession(code)) {
               return CompletableFuture.completedFuture(false);
           }
           int allowed = Math.clamp(level, 1, provider.getProfession(code).maxLevel());
           return provider.updateProgress(player, code, new ProfessionProgressRecord(allowed, 0))
               .thenApply(done -> true);
       }
   }
   ```

   Only this class names MCIdentity. The check of the plugin comes first, because the classes of MCIdentity do not exist on a server without it.

2. Call it: `ProfessionLevel.set(player.getUniqueId(), "miner", 10);`

## The Function

`CompletableFuture<Void> updateProgress(UUID player, String code, ProfessionProgress progress)`

- `new ProfessionProgressRecord(int level, int exp)` is the progress. `exp` is the EXP since the last level.
- It writes what you give it. It does not check the code or the maximum level, so the class above does.
- A player who wears the profession sees the new level as soon as the future completes.
- It can be called from any thread. The future completes on a storage thread. A storage failure is logged by MCIdentity, and the future completes with the error. Nothing was changed then.

## Without the Plugin

`set` returns false.

## Verification

1. Wear `miner`, set the level to 10, and run `/identity check`. `Level` is 10 and `Exp` is 0.
2. Quit and join. The level is still 10.
3. Set the level to 9999. It becomes the maximum of the profession.
