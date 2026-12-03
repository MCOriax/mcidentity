---
name: Add EXP Action
description: Steps for adding a new profession EXP action key that profession YAML files can reward.
---

# Add EXP Action

An EXP action is a lowercase key such as `break_ore` that a profession YAML file
maps to an EXP reward. Every top-level key in a profession file other than
`system_code`, `display_name`, `level`, `stats`, `stats_random` and `skins`
configures an EXP action (`ProfessionConfigLoader.RESERVED_PROFESSION_KEYS`).

`api/model/ActionType` is not involved. It only holds `EQUIP` and `UNEQUIP` for
the profession audit log.

## Steps

1. **Declare the key.** Add a constant to `bukkit/util/ExpAction`, in the
   matching category block.
2. **Listen for the event.** Add or extend one of the category listeners in
   `bukkit/listeners/` (for example `GatheringExpListener`). One responsibility
   per class.
3. **Grant EXP.** Go through `bukkit/util/ExperienceManager` rather than
   computing curves inline. Passive gains go through `PassiveExpService`.
4. **Folia safety.** Run the listener through
   [Folia Compatibility Check](../../prompts/folia-compatibility-check.md).
5. **Defaults.** Add the key to the default profession files that should reward
   it, in all three platform modules.
6. **Docs.** Update `wiki/guides/custom-exp.md`.
