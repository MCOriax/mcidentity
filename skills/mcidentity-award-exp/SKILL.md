---
name: mcidentity-award-exp
description: Lets another plugin give players EXP in the MCIdentity profession they wear, for its own actions or as a fixed amount. Use it when a quest, a boss or a minigame of your plugin should level up a profession.
metadata:
  tags: agents/skill plugin/mcidentity
  updated: "2026-12-25"
---

# Give a Player Profession EXP

Gives EXP to the profession an online player wears. MCIdentity handles the levels, stat points, sound and message.

## When to Use

- A player finishes something in your plugin, such as a quest, and should earn profession EXP.
- Server owners should decide in the profession how much your action gives.

Not for setting a level or taking EXP away.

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
       compileOnly 'io.github.mcoriax:mcidentity-common:7.5.0'
   }
   ```

   Never shade them into your jar.

## Steps

1. Add this class:

   ```java
   package com.example.myplugin;

   import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
   import org.bukkit.Bukkit;
   import org.bukkit.entity.Player;

   /** Gives profession EXP. The only class of this plugin that names MCIdentity. */
   public final class ProfessionExp {

       private ProfessionExp() {
       }

       /** MCIdentity, or null on a server without it. */
       private static MCIdentityProvider provider() {
           return Bukkit.getPluginManager().isPluginEnabled("MCIdentity")
               ? Bukkit.getServicesManager().load(MCIdentityProvider.class)
               : null;
       }

       /** Gives what the worn profession sets for the quest. */
       public static void questFinished(Player player, String quest) {
           MCIdentityProvider provider = provider();
           if (provider != null) {
               provider.awardExp(player.getUniqueId(), "myplugin_quest", quest);
           }
       }

       /** Gives a fixed amount in whatever profession the player wears. */
       public static void bonus(Player player, int exp) {
           MCIdentityProvider provider = provider();
           if (provider != null) {
               provider.awardExp(player.getUniqueId(), exp);
           }
       }
   }
   ```

   Only this class names MCIdentity. The check of the plugin comes first, because the classes of MCIdentity do not exist on a server without it.

2. Call it where the player earned it: `ProfessionExp.questFinished(player, "dragon");`

3. Choose a name for your action that no other plugin has, such as `myplugin_quest`, in lower case. Tell server owners to add it to a profession in the settings of MCIdentity. One reward for every quest:

   ```yaml
   myplugin_quest: 250
   ```

   Or one for each quest:

   ```yaml
   myplugin_quest:
     dragon: 1000
     delivery: 50~80
   ```

## Functions

| Function of `MCIdentityProvider` | Gives |
|---|---|
| `void awardExp(UUID player, String action)` | What the worn profession sets for the action |
| `void awardExp(UUID player, String action, String target)` | The same for one target. One reward without targets counts for every target. |
| `void awardExp(UUID player, int exp)` | Exactly this much, whatever the profession says |

- They return at once and can be called from any thread. The EXP comes a moment later on the thread of the player. A storage failure does not lose it: MCIdentity stores it later.
- Nothing happens, and nothing is logged, when the player is offline, the profession does not name the action, or the amount is 0 or less.
- `awardExp(player, action)` gives nothing when the profession has a map of targets for the action. Pass a target then.
- At the maximum level more EXP is lost.

## Without the Plugin

Both methods do nothing.

## Verification

1. Save it with `/mclibs settings set MCIdentity professions.miner.myplugin_quest 250`, restart the server and wear the profession.
2. Finish a quest, then run `/identity check`. `Exp` is 250 higher, or the level went up.
3. Without MCIdentity, the quest still finishes without an error.
