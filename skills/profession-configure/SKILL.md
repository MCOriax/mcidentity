---
name: profession-configure
description: Shows how to write a MCIdentity profession in a .yml file, with working examples of everything it can do, such as levels, stats, skins, EXP for 73 actions and effects. Use it when a server or a plugin needs a new profession or a change to one.
metadata:
  tags: agents/skill plugin/mcidentity
  updated: "2026-12-24"
---

# Configure a Profession

A profession is one `.yml` file. MCIdentity reads it when the server starts, and players can then wear the profession, earn EXP in it and level up.

This folder is complete. Nothing outside it is needed.

| File | What it holds |
|---|---|
| `SKILL.md` | A first profession, step by step |
| `fields.md` | Every key of the file, its default and its limits |
| `levels.md` | Levels, EXP per level and what a level gives |
| `stats.md` | `stats` and `stats_random` |
| `skins.md` | The head in the menu |
| `exp-values.md` | Every form an EXP reward can have |
| `exp-actions.md` | All 73 actions that can give EXP |
| `effects.md` | Effects that run while the profession is worn |
| `examples.md` | Complete professions to copy |
| `troubleshooting.md` | Every message in the console, and what to do |

## When to Use

- A server wants a profession of its own, such as a miner who earns EXP with ores.
- A profession gives too much or too little EXP.
- A plugin ships professions as files.

## Prerequisites

- MCIdentity 7.0.0 or newer and its required plugin MCLibs are in the `plugins` folder.
- `plugins/MCIdentity/config.yml` has `enable: true`. It is `false` after the first start.
- You can restart the server.

## Steps

1. Create the file `plugins/MCIdentity/professions/miner.yml`. The name must end with `.yml` in lower case. Files in folders inside `professions` are not read.

2. Write the profession:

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
   smelt_furnace: 3
   ```

   - `system_code` is the name that MCIdentity stores. Choose it once: when you change it, players keep their progress under the old code and start the new one at level 1.
   - `display_name` is what players see.
   - A miner needs 500 EXP for each level and stops at level 50.
   - `break_ore` gives EXP per ore, and nothing for an ore that is not in the list. `diamond_ore` gives a random amount from 20 to 30.
   - `smelt_furnace` gives 3 EXP for whatever is smelted.

3. Restart the server. There is no command that reloads professions, and a changed file also needs a restart.

4. Allow players to wear it. A player needs one of these permissions:

   | Permission | Allows |
   |---|---|
   | `mcoriax.mcidentity.profession.miner` | The profession with the code `miner` |
   | `mcoriax.mcidentity.profession.*` | Every profession |

5. Wear it with `/identity wear miner`, or choose it in the menu of `/identity`.

## Verification

1. The console shows this line at the start of the server:

   ```text
   Loaded profession config for: Miner (miner)
   ```

2. `/identity wear miner` answers `You are now wearing Miner.`
3. Break a coal ore, then run `/identity check`. The `Exp` line shows `2`.

## From a Plugin

A plugin can ship files in the same format. It hands their folder to MCIdentity in its `onEnable`:

```java
MCIdentityProvider provider = getServer().getServicesManager().load(MCIdentityProvider.class);
if (provider != null) {
    provider.registerProfessions(new File(getDataFolder(), "professions"));
}
```

When two professions have the same code, the first one is kept. MCIdentity reads its own `professions` folder before any plugin, so the file of the server owner wins.
