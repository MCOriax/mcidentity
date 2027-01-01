---
name: Known Issues
description: Known bugs, limitations, and technical debt currently present in the repository.
tags:
  - agents/state
updated: 2026-12-30
---

# Known Issues

## No CI on push or pull request ^no-push-ci

- **Where:** `.github/workflows/`
- **Symptom:** Only Publish (merged `release/{version}` pull request or `workflow_dispatch`) and Release run. Nothing runs tests on a push or pull request.
- **Workaround:** Run `./gradlew build` before review. See [[ci-pipeline]].
- **Evidence:** `.github/workflows/publish.yml`, `.github/workflows/release.yml`

## No tests for `api` ^untested-modules

- **Where:** `api/`
- **Symptom:** No test sources. A change there is verified only by compilation.
- **Workaround:** Run `./gradlew :common:test` and `./gradlew build`.
- **Evidence:** [[module-isolation]]

## Missing tag for 4.6.1 ^missing-tags

- **Where:** Git tags on the remote
- **Symptom:** `wiki/logs/4/6/1/CHANGELOG.md` exists, but the remote has no `v4.6.1` tag (tags run `v4.6.0` then `v4.7.0`).
- **Workaround:** None needed for new releases: Publish tags every merged release.
- **Evidence:** `git ls-remote --tags origin`, `wiki/logs/4/6/1/CHANGELOG.md`
