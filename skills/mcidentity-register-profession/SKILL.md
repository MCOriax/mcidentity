---
name: mcidentity-register-profession
description: Lets another plugin add professions to MCIdentity, from Java code or from the settings of the plugin. Use it when your plugin brings professions that players can wear.
metadata:
  tags: agents/skill plugin/mcidentity
  updated: "2026-12-26"
---

# Add Professions from a Plugin

Registers professions of your plugin, so that players can wear them like those of the server.

## When to Use

- Your plugin ships ready-made professions.
- A profession is made by your code, such as one for each kind of weapon.

Not for a server that only wants its own profession: the setting `professions` of MCIdentity needs no plugin.

## Prerequisites

- MCIdentity 8.0.0 or newer and its required plugin MCLibs, 0.10.0 or newer, on the server.
- Java 25.
- The `plugin.yml` of your plugin has `depend: [MCLibs, MCIdentity]`.
- Your `build.gradle` has the libraries. The credentials are a GitHub user name and a token with `read:packages`, in the environment variables `GITHUB_ACTOR` and `GITHUB_TOKEN`:

   ```groovy
   repositories {
       for (repository in ['MCOriax/mcidentity', 'MCEngine/mclibs']) {
           maven {
               url = "https://maven.pkg.github.com/${repository}"
               credentials {
                   username = System.getenv('GITHUB_ACTOR')
                   password = System.getenv('GITHUB_TOKEN')
               }
           }
       }
   }

   dependencies {
       compileOnly 'io.github.mcoriax:mcidentity-api:8.0.0'
       compileOnly 'io.github.mcoriax:mcidentity-common:8.0.0'
       compileOnly 'io.github.mcengine:mclibs-bukkit:0.10.0'
   }
   ```

   Never shade them into your jar.

## Steps

1. Register in `onEnable`. This plugin adds one profession in code and all professions of its settings:

   ```java
   package com.example.myplugin;

   import io.github.mcengine.mclibs.bukkit.settings.PluginSettings;
   import io.github.mcoriax.mcidentity.api.model.ProfessionDefinition;
   import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
   import org.bukkit.configuration.ConfigurationSection;
   import org.bukkit.plugin.java.JavaPlugin;

   import java.util.Map;

   public final class MyPlugin extends JavaPlugin {

       @Override
       public void onEnable() {
           PluginSettings.load(this);
           MCIdentityProvider provider = getServer().getServicesManager().load(MCIdentityProvider.class);
           if (provider == null) {
               getLogger().warning("MCIdentity is disabled, so there are no professions to add.");
               return;
           }

           ProfessionDefinition knight = ProfessionDefinition.builder("knight")
               .displayName("Knight")
               .levels(50, 2000)
               .baseStat("strength", 20)
               .expAction("kill_mob", Map.of("zombie", "20~30", "skeleton", "25"))
               .expAction("shield_block", "3")
               .build();
           if (!provider.registerProfession(knight)) {
               getLogger().info("The server has its own profession 'knight'. It is kept.");
           }

           ConfigurationSection professions = getConfig().getConfigurationSection("professions");
           if (professions != null) {
               provider.registerProfessions(professions.getValues(false));
           }
       }
   }
   ```

   `PluginSettings` of MCLibs fills `getConfig()` from the `settings.yml` in your jar and from the changes in the database, so the server owner changes a profession with `/mclibs settings set MyPlugin professions.miner.level.max 60`. Leave out the part you do not need.

2. For the settings, create `src/main/resources/settings.yml`. The key of a block is the code of the profession:

   ```yaml
   professions:
     miner:
       display_name: "Miner"
       level:
         max: 50
         exp_up: 500
       break_ore:
         coal_ore: 2
         iron_ore: 4
         diamond_ore: 20~30
   ```

## Functions

| Function of `MCIdentityProvider` | Result |
|---|---|
| `boolean registerProfession(ProfessionDefinition)` | `false` when the code exists already. The first one is kept. |
| `void registerProfessions(Map<String, ?> professions)` | Reads each entry as a profession, with the key as its code. One that is broken or whose code exists is skipped with a line in the console. |

## The Builder

`ProfessionDefinition.builder(String code)`, then any of these, then `build()`:

| Call | Default | Meaning |
|---|---|---|
| `displayName(String)` | the code with a capital first letter | The name players see |
| `levels(int maxLevel, int expPerLevel)` | 100, 10000 | The highest level, and the EXP each level costs. With 0 EXP nobody levels up. |
| `expAction(String action, String reward)` | none | EXP for an action: `"20"`, or a range `"10~15"` |
| `expAction(String action, Map<String, String> rewards)` | none | EXP by target such as `zombie`, or by amount such as `"1-10"`. The first range in the map that fits counts, so use a `LinkedHashMap` when ranges touch. |
| `effect(String id)` | none | An effect that a plugin registered |
| `skin(String base64)` | none | A head texture. The menu shows the first. |
| `baseStat(String name, int value)`, `statsRandom(String)` | none, `"0"` | Values that MCIdentity only keeps for other plugins. A player does not get them. |

An action can be one of MCIdentity, such as `break_ore`, `kill_mob`, `fish_caught` or `deal_damage`, or one of your own that your plugin awards.

`build()` throws an `IllegalArgumentException` when the code or the name is blank, the maximum level is below 1 or the EXP per level is below 0.

## Rules

- Register in `onEnable`. Professions cannot be removed or replaced while the server runs.
- The settings of MCIdentity are read first, so theirs win over yours with the same code. The code `player` belongs to MCIdentity.
- Never change a code later. The progress of the players is stored under it.

## Verification

1. Start the server. For the settings, the console shows `Loaded profession config for: Miner (miner)`.
2. Give yourself the permission `mcoriax.mcidentity.profession.*` and run `/identity wear knight`.
3. Kill a zombie, then run `/identity check`. `Exp` is between 20 and 30.
