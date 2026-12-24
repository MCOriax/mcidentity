# Changelog — 7.0.0

**Released:** 2026-12-24

One class, `MCIdentityProvider`, is now the whole API of MCIdentity. Another plugin can add
professions, effects and EXP actions from its own jar. Stored data, commands, permissions and
settings are unchanged.

## Added

- `MCIdentityProvider` is registered in Bukkit's services manager. See
  [Developer API Usage](../../../../reference/api.md).
- `registerProfession(ProfessionDefinition)` adds a profession from code, and
  `registerProfessions(File)` adds a folder of files.
- Effects: a plugin registers a `ProfessionEffect` with `registerEffect`, and a profession
  names it in the new key `effects`. It runs while a player wears the profession.
- `awardExp` gives EXP for an action of MCIdentity or of another plugin, or a fixed amount.
- Functions to read and change the worn profession, level, stats, live values and cooldown.
- The folder `skills/`, which teaches AI agents to use MCIdentity. It has a complete guide to
  profession files with an example of all 73 EXP actions.

## Changed

- A profession file with broken YAML or an invalid value is skipped with a line in the
  console. Before, a broken file became a profession with default values.
- The names of targets and actions in a profession file work in upper and lower case.
- A stat that a plugin adds reaches an online player at once.

## Removed

- The interface `IdentityProvider`, the class `MCIdentityManager`, and the static `instance`
  and `hasDatabase()` of `MCIdentityProvider`.
- `MCIdentityPlugin#registerProfessions(File)`. The function is on `MCIdentityProvider` now.

## Upgrading

Update the add-ons of MCIdentity together with it: MCIdentitySkills, MCIdentityRune,
MCIdentityCosmetic, MCIdentityProfessionExamples and MCBackpack. Older versions of them do not
work with 7.0.0. Then replace the jar and restart. Profession files and player data stay as
they are.
