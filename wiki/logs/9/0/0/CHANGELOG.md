# 9.0.0

## Changed

- MCIdentity now holds only the identity system: stats, stat points, health, food, energy and the storage of an identity.
- `/identity` shows the help.
- `ActiveProfessionSession` is now `IdentitySession`, without profession and progress.

## Added

- `IdentityDisplay`, so add-ons add action bar text and name tags.
- `MCIdentityDodgeEvent`.

## Removed

- Professions, EXP, effects, the profession menu, `/identity wear` and `/identity unwear`, and their permission nodes, events and API. They are in MCIdentityProfessions.
- The settings `professions`, `textures` and `profession_swap_cooldown`.
- The AI tool `mcidentity_get_my_identity`.
