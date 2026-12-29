---
name: Split Into Extensions
description: Professions and EXP left the core in 9.0.0, which now holds only the identity system.
tags:
  - agents/history
date: 2026-12-30
---

# Split Into Extensions

The owner asked to move the symbol (sigil) system into MCIdentitySigils and professions into MCIdentityProfessions, so a server installs only what it uses.

- Core 9.0.0 removes professions, EXP, effects and their commands, settings, events and API: [[0011-only-the-identity-system]].
- Added `IdentityDisplay` and `MCIdentityDodgeEvent`.
- The sigil system had left the core on 2026-05-09, so MCIdentitySigils rebuilds it.

## Verification

- Tests run with JDK 21 and a patched local MCLibs: 94 of 95 pass; the failure reads a source file relative to the module directory, which that setup does not use. The Gradle build with JDK 25 and a live server were not run.
