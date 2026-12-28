---
name: Agent Entry File
description: Entry point for AI agents working in the MCIdentity repository. Summarizes the repository and links to detailed docs, skills, current state, and history.
tags:
  - agents/entry
updated: 2026-12-24
---

# Agent Entry File

> [!info] Audience
> This file and everything under `.agents/` are written for AI agents working in this repository. Human-facing documentation lives in `README.md` and `wiki/`.

MCIdentity is a Minecraft profession manager for SpigotMC, PaperMC and Folia, shipped as one universal jar. Each player has one character keyed by their UUID, wears one profession at a time, and keeps per-profession level, EXP and stats. Skills, runes and cosmetics are separate add-on repositories that build on the published `api`, `common` and `bukkit` modules.

## Tech Stack

- Java 25 toolchain, Gradle 9.9.4 with the committed wrapper (`gradle/wrapper/gradle-wrapper.properties`, `settings.gradle`)
- Shared build logic from the `io.github.mcengine.build-logic` plugin (`build.gradle`); Shadow builds the server jar
- Storage: SQLite (default), MySQL, PostgreSQL, MongoDB and a central REST server
- Version 8.1.0 in `project-version` of `gradle.properties`, group `io.github.mcoriax`

## Repository Map

| Path | Purpose |
|------|---------|
| `api/` | Pure Java contracts and models. Published. |
| `common/` | `MCIdentityProvider`, the one API file, the classes behind it, storage backends, central server client. Published. |
| `bukkit/` | The plugin on every server: plugin class, commands, listeners, events. Published. Holds `plugin.yml` and `settings.yml`, and builds the server jar. |
| `tools/` | AI tools on the MCLibs agent contract. Bundled, not published. |
| `.github/workflows/` | `publish.yml` and `release.yml`. |
| `skills/` | Skills for server owners and developers of other plugins, published on the website. Public contract only. |
| `wiki/` | Human documentation. |

## Key Boundaries

- `MCIdentityProvider` holds the whole API and only delegates; everything else calls it. See [Decision 0007](.agents/decisions/0007-one-api-file.md).
- `MCIdentityPlugin` holds only what the server calls and hands it to `MCIdentityLifecycle`. Put API in `MCIdentityProvider`, never in the plugin class.
- `api` and `common` never import a platform type. See [Module Isolation](.agents/architecture/module-isolation.md).
- All persistence goes through `IMCIdentityDB`. See [Storage Abstraction](.agents/storage/storage-abstraction.md).
- Nothing blocks the game thread; world and player work runs through `PlatformScheduler`. See [Async First Policy](.agents/threading/async-first-policy.md) and [Folia Threading Model](.agents/threading/folia-threading-model.md).
- Never change `project-version` in `gradle.properties` without the owner's approval. See [Repository Rules](.agents/architecture/repository-rules.md).
- Every change is written to the log of MCLibs: `IdentityLogEntries` says what a call of `IMCIdentityDB` changed. Give a new storage function that changes something a case there, with a test, and never log a secret, chat text, a place or an item.

## External Integrations

- MCIdentity central server: REST contract in [Central Server REST Specs](.agents/central/central-server-rest-specs.md).
- MCLibs (`MCEngine/mclibs`), hard dependency: the scheduler, the AI contract, head textures and the HTTP client. Never copied or shaded; see [Repository Rules](.agents/architecture/repository-rules.md).
- MCAgents, optional: runs the `tools/` through the MCLibs contract; see [Repository Map](.agents/architecture/repository-map.md).
- MCMultiverse or MCRealm, optional: keeps the items of an identity. See [Decision 0010](.agents/decisions/0010-professions-and-identity-items.md).
- Add-on plugins (skills, runes, cosmetics) take `MCIdentityProvider` from the services manager and read `getActiveProfession(UUID)`; see [Identity Data Model](.agents/professions/identity-data-model.md).

## Documentation

### Architecture

- [Repository Map](.agents/architecture/repository-map.md): layout, commands, tests, entry points
- [Repository Rules](.agents/architecture/repository-rules.md): standing rules for any change
- [Module Isolation](.agents/architecture/module-isolation.md): pure Java layers and the boundary test
- [Safe Degradation](.agents/architecture/safe-degradation.md): failure handling for storage and central server

### Build and CI

- [Gradle Multi-Project Rules](.agents/build/gradle-multi-project-rules.md): convention plugin, module scoping, test inputs
- [Java 25 Toolchain](.agents/build/java-25-toolchain.md): toolchain provisioning and language level
- [Server Jar Export](.agents/build/server-jar-export.md): building and copying the universal jar
- [CI Pipeline](.agents/ci/ci-pipeline.md): the Publish and Release workflows

### Data, Threading, Security

- [Identity Data Model](.agents/professions/identity-data-model.md): characters, professions, stats
- [RAM Caching Rules](.agents/professions/ram-caching-rules.md): session cache update order
- [Storage Abstraction](.agents/storage/storage-abstraction.md): the persistence facade
- [Schema Migrations](.agents/storage/schema-migrations.md): table creation on boot
- [SQL Injection Prevention](.agents/storage/sql-injection-prevention.md): bound values and stat allow-list
- [Central Server REST Specs](.agents/central/central-server-rest-specs.md): the REST contract
- [Async First Policy](.agents/threading/async-first-policy.md): no blocking calls on the main thread
- [Folia Threading Model](.agents/threading/folia-threading-model.md): scheduler abstraction
- [Secret Management](.agents/security/secret-management.md): where secrets are read
- [Wiki Sync Rules](.agents/wiki/wiki-sync-rules.md): which `wiki/` page a change updates

## Skills

Each skill stands alone in its `SKILL.md`.

### For Changing This Repository

- [Feature Implementation Steps](.agents/skills/feature-implementation-steps/SKILL.md): any feature that crosses modules
- [Add a Provider Function](.agents/skills/add-provider-function/SKILL.md): new function of the API
- [Add EXP Action](.agents/skills/add-exp-action/SKILL.md): add a rewardable EXP action key
- [Create Database Backend](.agents/skills/create-database-backend/SKILL.md): add a storage backend
- [Folia Compatibility Check](.agents/skills/folia-compatibility-check/SKILL.md): audit a listener or task
- [Publish a Release](.agents/skills/publish-release/SKILL.md): ship an approved version
- [Retry a Failed Publish](.agents/skills/retry-publish/SKILL.md): recover a release that stopped halfway
- [Maintain Agent Docs](.agents/skills/maintain-agent-docs/SKILL.md): keep these docs current

### For Using MCIdentity

- [Configure a Profession](skills/profession-configure/SKILL.md): everything a profession can do
- [Read a Profession](skills/mcidentity-read-profession/SKILL.md): what a player wears
- [Register a Profession](skills/mcidentity-register-profession/SKILL.md): professions from code or a jar
- [Change a Profession](skills/mcidentity-change-profession/SKILL.md): put one on or take it off
- [Award EXP](skills/mcidentity-award-exp/SKILL.md): EXP for actions of another plugin
- [Set a Level](skills/mcidentity-set-level/SKILL.md): write level and EXP
- [Add an Effect](skills/mcidentity-add-effect/SKILL.md): run code while a profession is worn
- [Read Stats](skills/mcidentity-read-stats/SKILL.md): level, stats and live values
- [Change Stats](skills/mcidentity-change-stats/SKILL.md): stats and stat points
- [Change Health](skills/mcidentity-change-health/SKILL.md): health, food and energy now
- [Use Identity Storage](skills/mcidentity-use-identity-storage/SKILL.md): inventory and ender chest of an identity
- [Listen to Events](skills/mcidentity-listen-events/SKILL.md): react to or stop a change

## State and History

- [Project Status](.agents/state/project-status.md): current state of the repository
- [Open Work](.agents/state/open-work.md): in-progress and planned work
- [Known Issues](.agents/state/known-issues.md): known bugs and limitations
- [History Index](.agents/history/history-index.md): chronological record of changes
- [Decisions Index](.agents/decisions/decisions-index.md): significant technical decisions

## Working Rules

- Before starting a task, read Project Status and Open Work.
- After changing the repository, update the affected `.agents/` files and add a history entry, as described in [Maintain Agent Docs](.agents/skills/maintain-agent-docs/SKILL.md).
