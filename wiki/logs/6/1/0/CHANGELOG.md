# Changelog — 6.1.0

**Released:** 2026-12-23

MCIdentity holds the profession system, and add-ons bring the professions. The 21 example
professions moved to
[MCIdentityProfessionExamples](https://github.com/MCOriax/mcidentity-profession-examples).

## Added

- `MCIdentityPlugin#registerProfessions(File)` lets an add-on register a folder of
  profession files. See [Developer API Usage](../../../../reference/api.md).
- A hint in the console when no profession is configured.
- A description of every source package in the published libraries.

## Changed

- A new server starts with the `player` profession only. Install
  MCIdentityProfessionExamples, or write your own files in
  `plugins/MCIdentity/professions/`.
- A `professions/player.yml` file is skipped with a console line. It never had an effect.
- MCIdentity is open core now. The license is the MCOriax Open Core License: the MIT
  License, with the condition to say where the original comes from.

## Removed

- The 21 profession files in the jar.

## Upgrading

Replace the jar and restart. A server that already has files in
`plugins/MCIdentity/professions/` keeps them, and they win over the files of an add-on.
