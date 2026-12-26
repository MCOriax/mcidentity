# Changelog: 8.0.0

**Released:** 2026-12-26

Professions are in the database now, and every identity can own an inventory and an ender chest.

## Added

- Every identity can own an inventory and an ender chest, apart from what the player carries. Both are off at first. `/identity inventory set <true|false>` and `/identity enderchest set <true|false>` switch them, each on its own, and the choice is saved in the database.
- `/identity inventory [page]` and `/identity enderchest [page]` open them. MCMultiverse or MCRealm keeps the items, so one of the two must be installed.
- For developers: `isStorageEnabled`, `setStorageEnabled` and `openStorage` in `MCIdentityProvider`.

## Changed

- Professions are settings, not files. Add one in the console with `mclibs settings set MCIdentity professions.miner {display_name: Miner, level: {max: 50, exp_up: 500}, break_ore: {coal_ore: 2}}`, or tell the AI with `/identity chat`. Read [Custom Profession EXP Gain](../../../../guides/custom-exp.md).
- The texture of the back button is the setting `textures.back_button`.
- For developers: `registerProfessions` takes the values of a settings block instead of a folder.
- The jar contains the license.

## Removed

- `/identity wiki`.
- The folder `professions/` and the file `textures.yml` are not read any more.

## Upgrading

Update MCLibs to 0.10.0 first, and MCIdentityProfessionExamples to 0.7.0 if you use it. Your own professions do not move by themselves: save each one as a setting before you restart. Players keep their level and EXP, as long as the code of the profession stays the same.

The nodes `mcoriax.mcidentity.command.inventory` and `mcoriax.mcidentity.command.enderchest` belong to everyone, and the same nodes with `.set` belong to operators.
