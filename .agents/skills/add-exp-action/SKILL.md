---
name: add-exp-action
description: Steps for adding a new profession EXP action key that profession YAML files can reward. Use when a new gameplay event should grant profession EXP.
metadata:
  tags: agents/skill area/professions
  related: "create-custom-profession folia-compatibility-check"
  updated: "2026-12-14"
---

# Add EXP Action

Outcome: a new lowercase EXP action key (such as `break_ore`) that profession YAML files can map to an EXP reward.

## When to Use

- A new gameplay event should grant profession EXP.

## Prerequisites

- Every top-level key in a profession file other than `system_code`, `display_name`,
  `level`, `stats`, `stats_random` and `skins` is an EXP action
  (`ProfessionConfigLoader.RESERVED_PROFESSION_KEYS`).
- `api/model/ActionType` is not involved; it only holds `EQUIP` and `UNEQUIP` for the
  profession audit log.

## Steps

1. **Declare the key.** Add a constant to `bukkit/util/ExpAction`, in the matching
   category block.
2. **Listen for the event.** Add or extend one of the category listeners in
   `bukkit/listeners/` (for example `GatheringExpListener`). One responsibility per class.
3. **Grant EXP.** Go through `bukkit/util/ExperienceManager` rather than computing
   curves inline. Passive gains go through `PassiveExpService`.
4. **Folia safety.** Review the listener with [Folia Compatibility Check](../folia-compatibility-check/SKILL.md).
5. **Defaults.** Add the key to the default profession files that should reward it, in
   all three platform modules (`platforms/*/src/main/resources/professions/`).
6. **Docs.** Update `wiki/guides/custom-exp.md`.

## Verification

```bash
./gradlew build
```
