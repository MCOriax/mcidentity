---
name: mcidentity-register-profession
description: Lets another plugin add professions to MCIdentity, from Java code or from the .yml files in its jar. Use it when your plugin brings professions that players can wear.
metadata:
  tags: agents/skill plugin/mcidentity
  updated: "2026-12-24"
---

# Add Professions from a Plugin

Registers professions of your plugin, so that players can wear them like those of the server.

## When to Use

- Your plugin ships ready-made professions.
- A profession is made by your code, such as one for each kind of weapon.

Not for a server that only wants its own profession: a `.yml` file in `plugins/MCIdentity/professions/` needs no plugin.

## Prerequisites

- MCIdentity 7.0.0 or newer and its required plugin MCLibs on the server, with `enable: true` in `plugins/MCIdentity/config.yml`.
- Java 25.
- The `plugin.yml` of your plugin has `depend: [MCIdentity]`.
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
       compileOnly 'io.github.mcoriax:mcidentity-api:7.2.1'
       compileOnly 'io.github.mcoriax:mcidentity-common:7.2.1'
   }
   ```

   Never shade them into your jar.

## Steps

1. Register in `onEnable`. This plugin adds one profession in code and all files of its folder `professions`:

   ```java
   package com.example.myplugin;

   import io.github.mcoriax.mcidentity.api.model.ProfessionDefinition;
   import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
   import org.bukkit.plugin.java.JavaPlugin;

   import java.io.File;
   import java.util.List;
   import java.util.Map;

   public final class MyPlugin extends JavaPlugin {

       /** The files in src/main/resources/professions. */
       private static final List<String> FILES = List.of("miner.yml");

       @Override
       public void onEnable() {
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

           File folder = new File(getDataFolder(), "professions");
           for (String file : FILES) {
               if (!new File(folder, file).exists()) {
                   saveResource("professions/" + file, false);
               }
           }
           provider.registerProfessions(folder);
       }
   }
   ```

   Files that are copied to the data folder can be changed by the server owner. Leave out the part you do not need.

2. For the file, create `src/main/resources/professions/miner.yml`:

   ```yaml
   system_code: miner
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
| `void registerProfessions(File folder)` | Reads every `.yml` file directly in the folder. Files that are broken or whose code exists are skipped with a line in the console. |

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
- The files of the server owner are read first, so theirs win over yours with the same code. The code `player` belongs to MCIdentity.
- Never change a code later. The progress of the players is stored under it.

## Verification

1. Start the server. For a file, the console shows `Loaded profession config for: Miner (miner)`.
2. Give yourself the permission `mcoriax.mcidentity.profession.*` and run `/identity wear knight`.
3. Kill a zombie, then run `/identity check`. `Exp` is between 20 and 30.
