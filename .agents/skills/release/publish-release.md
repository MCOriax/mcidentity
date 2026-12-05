---
name: Publish a Release
description: Publish the api, common and bukkit jars to GitHub Packages and tag v{version} by merging a release/{version} pull request. Use when an approved version is ready to ship.
tags:
  - agents/skill
  - area/release
related:
  - "[[ci-pipeline]]"
  - "[[secret-management]]"
  - "[[engine-jar-export]]"
  - "[[0001-publish-and-tag-from-release-branch]]"
updated: 2026-12-04
---

# Publish a Release

A release publishes `api`, `common` and `bukkit` to the GitHub Maven registry and creates the tag `v{version}`, driven by `.github/workflows/publish.yml`.

## When to Use

- The owner approved a `project-version` bump in `gradle.properties` and it is ready to merge to `master`.
- A Publish run failed and must be retried.

## Prerequisites

- `project-version` in `gradle.properties` is the approved Semantic Version (`Major.Minor.Patch`).
- The work is on a branch named `release/{version}` where `{version}` equals `project-version`.
- Credentials come from the environment (`GITHUB_ACTOR`, `GITHUB_TOKEN`), never from files. See [[secret-management]].

## Steps

1. Open the pull request from `release/{version}` into `master` and merge it. Publish runs only for a merged pull request from a `release/{version}` branch. Any other merge or push publishes nothing.
2. The workflow reads `project-version` and looks for the tag `v{version}`.
   - Tag exists: the run stops.
   - Tag missing: it runs `./gradlew build`, then `./gradlew publish` for `api`, `common` and `bukkit`, then creates the annotated tag `v{version}` on the merge commit.
3. The Release workflow then attaches the engine jar to the GitHub release for the tag (see [[ci-pipeline]]).
4. To retry after a failure, run Publish by hand with `workflow_dispatch` on `master`.

## Verification

- The tag `v{version}` exists on the remote and the three artifacts appear in the registry under `io.github.mcoriax`.

## Troubleshooting

> [!failure] Publish succeeded but tagging failed
> GitHub Packages rejects a second publish of the same version. Create the `v{version}` tag by hand on the published commit instead of re-running.

> [!failure] Run fails on the version check
> The `{version}` in the branch name is not the merged `project-version`. Fix the branch name or the version.

> [!note] Manual fallback
> Only when the workflow cannot run: export `GITHUB_ACTOR` and `GITHUB_TOKEN` (scope `write:packages`), run `./gradlew publish`, then create and push the `v{version}` tag.

## Related

- [[engine-jar-export|Engine Jar Export]]: the shaded engine jar is not published to the registry.
- [[gradle-multi-project-rules|Gradle Multi-Project Rules]]: platform APIs stay `compileOnly` and never enter the published jars.
