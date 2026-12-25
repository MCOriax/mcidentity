---
name: add-exp-action
description: Steps for adding a new profession EXP action key that profession YAML files can reward. Use when a new gameplay event should grant profession EXP.
metadata:
  tags: agents/skill area/professions
  related: "folia-compatibility-check"
  updated: "2026-12-25"
---

# Add an EXP Action

Outcome: a new EXP action key in lower case, such as `break_ore`, that profession files can map to a reward.

## When to Use

- A new gameplay event should grant profession EXP.

An action that belongs to another plugin needs no change here: that plugin calls `MCIdentityProvider#awardExp` with a key of its own.

## Prerequisites

- Every top-level key of a profession file is an action, except `system_code`, `display_name`, `level`, `stats`, `stats_random`, `skins` and `effects` (`ProfessionConfigLoader`). The new key must not be one of them.
- An action is rewarded by nothing, by a target such as `zombie`, or by an amount such as damage.

Paths below are in `bukkit/src/main/java/io/github/mcoriax/mcidentity/bukkit/`.

## Steps

1. Add a constant to `util/ExpAction.java`, in the block of its category.
2. Add or extend a listener in `listeners/`, such as `GatheringExpListener`. A new listener class is added to `ExpListeners`. Use `ignoreCancelled = true` and the priority `MONITOR`, so a cancelled event gives nothing.
3. Call `awardExp(player, action)`, `awardExp(player, action, target)` or `awardExp(player, action, amount)` of `util/ExperienceManager.java`. Never compute a reward or a level in the listener. EXP that comes in every second goes through `PassiveExpService`.
4. The listener stays on the thread of the event and touches only the player and the block of that event. World or player work elsewhere goes through `plugin.scheduler()`.
5. Pay for the result and not for the click, and limit what a player can repeat for free:
   - `util/ResultClick#takesItem`: a click on a result slot really moves the item.
   - `util/BlockMark#payOnce`: a place in the world pays once. Add a mark of your own to the enum.
   - `util/FairFight#pays`: the opponent is no player, armor stand, pet or spawner mob.
   - `util/CooldownTracker`: one reward in a time. Clear it when the player quits.
   - The server can skip the action of a click, for example while sneaking. Look at the block one tick later, the way `SpecialtyFarmingExpListener#onCollectHoney` does.
6. Update, in the same commit:
   - `skills/profession-configure/exp-actions.md`: a row in the table of its category, and its YAML block. Correct the number of actions there and in `SKILL.md` of the same folder.
   - `skills/profession-configure/examples.md`: the example "Everything".
   - `wiki/guides/custom-exp.md`.
7. The example professions live in the MCIdentityProfessionExamples add-on. Tell the owner when one should reward the new key.

## Verification

```bash
./gradlew :bukkit:test
./gradlew build
```

`ProfessionSkillTest` fails when the published skill does not name the new key.
