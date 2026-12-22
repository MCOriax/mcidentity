---
name: Known Issues
description: Known bugs, limitations, and technical debt currently present in the repository.
tags:
  - agents/state
updated: 2026-12-22
---

# Known Issues

## No CI on push or pull request ^no-push-ci

- **Where:** `.github/workflows/`
- **Symptom:** Only Publish (merged `release/{version}` pull request or `workflow_dispatch`) and Release run. Nothing runs tests on a push or pull request.
- **Workaround:** Run `./gradlew build` before review. See [[ci-pipeline]].
- **Evidence:** `.github/workflows/publish.yml`, `.github/workflows/release.yml`

## Placeholder license ^placeholder-license

- **Where:** `LICENSE`
- **Symptom:** The file holds only `# License`, with no license type, holder or year.
- **Workaround:** None. Do not invent a license.
- **Evidence:** `LICENSE`

## No tests for `api` ^untested-modules

- **Where:** `api/`
- **Symptom:** No test sources. A change there is verified only by compilation.
- **Workaround:** Run `./gradlew :common:test` and `./gradlew build`.
- **Evidence:** [[module-isolation]]

## No `deal_damage` EXP against players ^pvp-damage-exp

- **Where:** `bukkit/listeners/StatsListener`, `bukkit/listeners/CombatExpListener`
- **Symptom:** A player with a session absorbs a hit into their own health, which sets the event damage to 0 before EXP is awarded. The attacker's `deal_damage`, `deal_ranged_damage` and `critical_hit` EXP then sees 0.
- **Workaround:** None. `receive_damage` EXP of the victim is right.
- **Evidence:** `StatsListener#onEntityDamage`

## Missing tag for 4.6.1 ^missing-tags

- **Where:** Git tags on the remote
- **Symptom:** `wiki/logs/4/6/1/CHANGELOG.md` exists, but the remote has no `v4.6.1` tag (tags run `v4.6.0` then `v4.7.0`).
- **Workaround:** None needed for new releases: Publish tags every merged release.
- **Evidence:** `git ls-remote --tags origin`, `wiki/logs/4/6/1/CHANGELOG.md`
