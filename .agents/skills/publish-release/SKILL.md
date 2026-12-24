---
name: publish-release
description: Publish the api, common and bukkit jars to GitHub Packages and create the tag and the GitHub release by merging a release/{version} pull request. Use when an approved version is ready to ship.
metadata:
  tags: agents/skill area/release
  related: "ci-pipeline secret-management engine-jar-export 0001-publish-and-tag-from-release-branch"
  updated: "2026-12-24"
---

# Publish a Release

Outcome: `api`, `common` and `bukkit` in the GitHub Maven registry, the tag `v{version}`, and a GitHub release with the engine jar.

## When to Use

- The owner approved a new `project-version` and the work is ready for `master`.

## Prerequisites

- The owner approved the version. It is a Semantic Version, `Major.Minor.Patch`.
- `./gradlew build` passes.

## Steps

1. Create the branch `release/{version}` from `master`.
2. Set `project-version` in `gradle.properties` to `{version}`.
3. Write `wiki/logs/{Major}/{Minor}/{Patch}/CHANGELOG.md` and add its row to `wiki/logs/INDEX.md`. The GitHub release takes its text from this file.
4. Set the version in `skills/*/SKILL.md` and `skills/profession-configure/effects.md` (the `compileOnly` lines) when the public API changed.
5. Open the pull request from `release/{version}` into `master`. The owner decides about the merge.
6. The merge starts `.github/workflows/publish.yml`. It compares the version in the branch name with `project-version`, stops when the tag `v{version}` exists, and otherwise builds, publishes the three jars and creates the tag. No other merge or push publishes anything.
7. `.github/workflows/release.yml` then builds the engine jar from the tag and creates the GitHub release.

## Verification

- The tag `v{version}` exists on the remote.
- The packages `io.github.mcoriax:mcidentity-api`, `-common` and `-bukkit` have the version.
- The GitHub release has `MCIdentity-{version}.jar`.
