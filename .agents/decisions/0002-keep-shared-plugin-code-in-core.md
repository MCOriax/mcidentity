---
name: 0002 Keep Shared Plugin Code in the Core
description: Code shared by the MCIdentity add-ons lives in this repository and is published to GitHub Packages, not in a new repository.
tags:
  - agents/decision
date: 2026-10-11
status: superseded
related:
  - "[[central-server-rest-specs]]"
  - "[[0001-publish-and-tag-from-release-branch]]"
  - "[[0005-shared-code-from-mclibs]]"
---

# 0002 Keep Shared Plugin Code in the Core

## Context

Phase 2 measured duplicated code across the add-on repositories and needed one home for the shared parts.

## Decision

The owner chose to keep shared plugin code in this core repository. `api`, `common` and `bukkit` are published by the publish workflow; add-ons depend on them as packages.

## Consequences

Add-ons build on `CentralHttpClient` and the shared scheduler types from this repository. Changes to published modules affect the add-ons, so keep them backward compatible and bump versions only with owner approval.

## Evidence

- [[2026-10-11-phase-2-findings]]
- `common/`, `bukkit/`
