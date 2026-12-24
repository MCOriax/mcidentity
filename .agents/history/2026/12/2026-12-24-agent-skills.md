---
name: 2026-12-24 Agent Skills
description: Added the published skills folder for users of MCIdentity and made every repository skill stand alone.
tags:
  - agents/history
date: 2026-12-24
---

# Agent Skills

**Status:** done on `docs/agent-skill`, not released

## Summary

`skills/` holds skills for server owners and developers of other plugins. Every skill does one job and can be followed with nothing but its own file.

## Changes

- `skills/profession-configure/` shows every part of a profession file, with an example of all 73 EXP actions.
- Ten skills `skills/mcidentity-*` cover the public functions of `MCIdentityProvider` and the three events.
- `ProfessionSkillTest` loads every YAML example and checks the action keys against `ExpAction`.
- New repository skills `add-provider-function` and `retry-publish`, the second split from `publish-release`. The skill `create-custom-profession` is removed; `skills/profession-configure/` replaces it.
- The other repository skills hold the facts they only linked before.

## Verification

- `./gradlew build` passed. Every Java class in `skills/` was compiled against the modules. Nothing was run on a live server.

## Related

- [[0007-one-api-file|One API File]]
- [[wiki-sync-rules|Wiki Sync Rules]]
