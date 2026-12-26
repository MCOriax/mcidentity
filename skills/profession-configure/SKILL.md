---
name: profession-configure
description: Shows how to write a MCIdentity profession in the settings of the server, with working examples of everything it can do, such as levels, stats, skins, EXP for 73 actions and effects. Use it when a server or a plugin needs a new profession or a change to one.
metadata:
  tags: agents/skill plugin/mcidentity
  updated: "2026-12-26"
---

# Configure a Profession

A profession is a block of settings in the database of MCLibs. MCIdentity reads it when the server starts, and players can then wear the profession, earn EXP in it and level up.

This folder is complete. Nothing outside it is needed.

| File | What it holds |
|---|---|
| `SKILL.md` | A first profession, step by step |
| `fields.md` | Every key of a profession, its default and its limits |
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
- A plugin ships professions.

## Prerequisites

- MCIdentity 8.0.0 or newer and its required plugin MCLibs are in the `plugins` folder.
- You can restart the server.

## Steps

1. Choose a code, such as `miner`. MCIdentity stores the progress of the players under it. Choose it once: when you change it, players keep their progress under the old code and start the new one at level 1.

2. Write the profession. This is how the parts belong together:

   ```yaml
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

   - `display_name` is what players see.
   - A miner needs 500 EXP for each level and stops at level 50.
   - `break_ore` gives EXP per ore, and nothing for an ore that is not in the list. `diamond_ore` gives a random amount from 20 to 30.
   - `smelt_furnace` gives 3 EXP for whatever is smelted.

3. Save it as the setting `professions.miner`. The part behind the dot is the code. Use one of these ways:

   - **In the console, as one line.** A block is in `{ }`, a list in `[ ]`, and a comma is between two entries:

     ```text
     mclibs settings set MCIdentity professions.miner {display_name: Miner, level: {max: 50, exp_up: 500}, break_ore: {coal_ore: 2, iron_ore: 4, diamond_ore: 20~30}, smelt_furnace: 3}
     ```

   - **Part by part**, also in the chat, where a line is short:

     ```text
     /mclibs settings set MCIdentity professions.miner.display_name Miner
     /mclibs settings set MCIdentity professions.miner.level.max 50
     /mclibs settings set MCIdentity professions.miner.break_ore.coal_ore 2
     ```

   - **With the AI**, when MCAgents and MCAgentsChat are installed: `/identity chat`, then say what the profession does.

   The commands need the permission `mcengine.mclibs.command.settings`, which operators have. MCLibs keeps the setting in its database, and every server that shares this database gets the profession.

4. Restart the server. There is no command that reloads professions, and a change also needs a restart.

5. Allow players to wear it. A player needs one of these permissions:

   | Permission | Allows |
   |---|---|
   | `mcoriax.mcidentity.profession.miner` | The profession with the code `miner` |
   | `mcoriax.mcidentity.profession.*` | Every profession |

6. Wear it with `/identity wear miner`, or choose it in the menu of `/identity`.

## Verification

1. The console shows this line at the start of the server:

   ```text
   Loaded profession config for: Miner (miner)
   ```

2. `/identity wear miner` answers `You are now wearing Miner.`
3. Break a coal ore, then run `/identity check`. The `Exp` line shows `2`.

## Change or Remove One

```text
/mclibs settings get MCIdentity professions.miner
/mclibs settings set MCIdentity professions.miner.level.max 60
/mclibs settings remove MCIdentity professions.miner
```

The first line shows it, the second changes one part, the third removes the profession after the next restart. The progress of the players stays stored under its code.

## From a Plugin

A plugin can bring professions in the same form, in a block of its own settings:

```java
MCIdentityProvider provider = getServer().getServicesManager().load(MCIdentityProvider.class);
ConfigurationSection professions = getConfig().getConfigurationSection("professions");
if (provider != null && professions != null) {
    provider.registerProfessions(professions.getValues(false));
}
```

When two professions have the same code, the first one is kept. MCIdentity reads its own settings before any plugin, so the profession of the server owner wins.
