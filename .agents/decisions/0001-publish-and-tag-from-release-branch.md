---
name: 0001 Publish and Tag From the Release Branch
description: The core publishes the api, common and bukkit jars and tags v{version} itself when a release/{version} pull request merges.
tags:
  - agents/decision
date: 2026-10-25
status: accepted
related:
  - "[Publish a Release](../skills/publish-release/SKILL.md)"
  - "[[ci-pipeline]]"
---

# 0001 Publish and Tag From the Release Branch

## Context

GitHub Packages rejects a second publish of the same version, so tagging must come after publishing. A plain push or a version bump merged from another branch must not publish.

## Decision

`.github/workflows/publish.yml` runs when a pull request from a `release/{version}` branch merges and `{version}` equals the merged `project-version`. If tag `v{version}` is missing it runs `./gradlew build`, `./gradlew publish`, then creates the annotated tag. `workflow_dispatch` on `master` retries. Merged to `master` as `release.yml` on 2026-10-11, renamed to `publish.yml`, and gated on release branches on 2026-10-25.

## Consequences

A release is the approved version bump merged from `release/{version}`. If publishing succeeded but tagging failed, create the tag by hand instead of re-running. The first run published 4.7.0 and tagged `v4.7.0`.

## Evidence

- `.github/workflows/publish.yml`
- [[2026-10-25-plugin-unification]]
- [[2026-10-11-phase-2-findings]]
