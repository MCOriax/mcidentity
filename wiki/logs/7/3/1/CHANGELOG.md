# Changelog: 7.3.1

**Released:** 2026-12-25

EXP is always saved right, and saving is faster.

## Fixed

- With MySQL and PostgreSQL, an older EXP value could be saved after a newer one when a player earned EXP
  quickly. The changes of one player are now saved in the order they happened.

## Changed

- SQLite, MySQL and PostgreSQL keep their connections open instead of opening one for every save.
- When EXP arrives faster than the storage saves it, only the newest value is written.

## Upgrading

Replace the jar and restart. Configuration, commands and permissions did not change.
