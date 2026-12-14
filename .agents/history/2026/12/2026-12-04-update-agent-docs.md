---
name: 2026-12-04 Update Agent Docs
description: Rebuilt AGENTS.md and .agents/ into domain folders with state, decisions and history, following the agent docs rules.
tags:
  - agents/history
  - area/agent-docs
date: 2026-12-04
related:
  - "[Maintain Agent Docs](../../../skills/maintain-agent-docs/SKILL.md)"
  - "[[2026-12-02-restructure-agent-docs]]"
---

# 2026-12-04 Update Agent Docs

## Summary

The agent docs moved from topic folders (`index/`, `rules/`, `knowledge/`, `memory/`, ...) into domain folders named after the repository. No code, version or build file changed. Build and tests were not run.

## Changes

- `AGENTS.md`: rewritten as the entry index with relative links.
- `.gitignore`: added `.agents/plans/`.

## Verification

- Duplicate file name, frontmatter, wikilink and `AGENTS.md` link checks: pass.
- `./gradlew build`: not run.

## Agent Docs Updated

- Created: [Maintain Agent Docs](../../../skills/maintain-agent-docs/SKILL.md), [[project-status]], [[open-work]], [[known-issues]], [[decisions-index]], [[history-index]], the four decision records, [[2026-12-02-restructure-agent-docs]] and this entry.
- Moved into `architecture/`: [[repository-map]] (from `wiki/context/`), [[repository-rules]] (from `rules/repository.md`), [[safe-degradation]] (from `ethics/`).
- Moved into `build/`: [[gradle-multi-project-rules]], [[java-25-toolchain]] (from `dependencies/`), [[engine-jar-export]] (from `deploy/`).
- Moved into other domains: [[ci-pipeline]] to `ci/`, [[central-server-rest-specs]] to `central/`, [[identity-data-model]] and [[ram-caching-rules]] to `professions/`, [[storage-abstraction]], [[sql-injection-prevention]] and [[schema-migrations]] to `storage/`, [[async-first-policy]] and [[folia-threading-model]] to `threading/`, [[wiki-sync-rules]] to `wiki/`.
- Moved into `skills/`: [Feature Implementation Steps](../../../skills/feature-implementation-steps/SKILL.md) (from `planning/`), [Create Custom Profession](../../../skills/create-custom-profession/SKILL.md) (from `prompts/`), [Publish a Release](../../../skills/publish-release/SKILL.md) (from `deploy/`), [Folia Compatibility Check](../../../skills/folia-compatibility-check/SKILL.md) (from `prompts/`).
- Updated: [[module-isolation]], [[secret-management]], [Create Platform Implementation](../../../skills/create-platform-implementation/SKILL.md), [Add EXP Action](../../../skills/add-exp-action/SKILL.md), [Create Database Backend](../../../skills/create-database-backend/SKILL.md).
- Migrated into `history/`: the ten task records from `memory/tasks/` (see [[history-index]]); `memory/decisions/release-workflow.md` became [[0001-publish-and-tag-from-release-branch]]; `memory/state/repository-state.md` was replaced by the state files.
- Removed: `index/` (replaced by `AGENTS.md`), `tools/schema-validator.json` and `tools/yaml-profession-linter.json` (tool definitions with no implementation in the repository), and the emptied `memory/`, `rules/`, `knowledge/`, `dependencies/`, `deploy/`, `database/`, `api/`, `workflows/`, `performance/`, `planning/`, `prompts/`, `ethics/`, `docs/` folders.

## Follow-ups

- [ ] Run `./gradlew build` and record the result in [[project-status]].
