---
name: Agents Index
description: Lists every instruction, knowledge, skill and tool file in the MCIdentity .agents/ set, except memory.
---

# Agents Index

Scope: `.agents/` except `.agents/memory/` and `.agents/index/`.
Parent: [Root Index](root-index.md).

Every file added to or removed from this scope gets its row here in the same commit.

## Rules

| File | Purpose |
|---|---|
| [`rules/repository.md`](../rules/repository.md) | Rules specific to this repository: module boundaries, storage facade, build commands, and the scope boundary against the add-on repositories. |

## Planning

| File | Purpose |
|---|---|
| [`planning/feature-implementation-steps.md`](../planning/feature-implementation-steps.md) | Bottom-up implementation planning template. |

## Prompts

| File | Purpose |
|---|---|
| [`prompts/folia-compatibility-check.md`](../prompts/folia-compatibility-check.md) | Region-threading violation check template. |
| [`prompts/profession-generator.md`](../prompts/profession-generator.md) | Few-shot profession YAML generator. |

## Architecture

| File | Purpose |
|---|---|
| [`architecture/module-isolation.md`](../architecture/module-isolation.md) | `api`/`common` must never import platform types. |
| [`architecture/storage-abstraction.md`](../architecture/storage-abstraction.md) | Maintain the `IMCIdentityDB` facade. |

## Knowledge

| File | Purpose |
|---|---|
| [`knowledge/folia-threading-model.md`](../knowledge/folia-threading-model.md) | Folia schedulers and the `PlatformScheduler` abstraction. |
| [`knowledge/identity-data-model.md`](../knowledge/identity-data-model.md) | One character per player keyed by the player UUID, the worn profession, per profession progress, caching. |

## Wiki

| File | Purpose |
|---|---|
| [`wiki/context/repository-map.md`](../wiki/context/repository-map.md) | Orientation before any work: layout, build and test commands, entry points, generated paths, build traps. |

## Skills

| File | Purpose |
|---|---|
| [`skills/create-database-backend.md`](../skills/create-database-backend.md) | Implement a new `IMCIdentityDB` storage backend. |
| [`skills/add-exp-action.md`](../skills/add-exp-action.md) | Add a new profession EXP trigger. |
| [`skills/create-platform-implementation.md`](../skills/create-platform-implementation.md) | Add a new target platform (Sponge, Fabric, etc.). |

## API

| File | Purpose |
|---|---|
| [`api/central-server-rest-specs.md`](../api/central-server-rest-specs.md) | Central server REST communication contract. |

## Database

| File | Purpose |
|---|---|
| [`database/sql-injection-prevention.md`](../database/sql-injection-prevention.md) | `PreparedStatement` and `StatKeys` allow-list enforcement. |
| [`database/schema-migrations.md`](../database/schema-migrations.md) | Auto schema generation and idempotent re-runs. |

## Security

| File | Purpose |
|---|---|
| [`security/secret-management.md`](../security/secret-management.md) | Tokens read from env/config only, never hardcoded. |
| [`security/insecure-deserialization.md`](../security/insecure-deserialization.md) | Safe handling of serialized `ItemStack`/inventory blobs. |

## Performance

| File | Purpose |
|---|---|
| [`performance/async-first-policy.md`](../performance/async-first-policy.md) | Never block the main thread on persistence. |
| [`performance/ram-caching-rules.md`](../performance/ram-caching-rules.md) | RAM-first updates, async writes, bulk EXP flush. |

## Dependencies

| File | Purpose |
|---|---|
| [`dependencies/gradle-multi-project-rules.md`](../dependencies/gradle-multi-project-rules.md) | Module scoping, the `compileOnly` rule for bundled modules, the publishing gate, the silent no-`build.gradle` skip, and engine shading. |
| [`dependencies/java-25-toolchain.md`](../dependencies/java-25-toolchain.md) | Java 25 features and the Foojay toolchain. |

## Deploy

| File | Purpose |
|---|---|
| [`deploy/github-packages-publishing.md`](../deploy/github-packages-publishing.md) | Publish jars to the GitHub Maven registry. |
| [`deploy/engine-jar-export.md`](../deploy/engine-jar-export.md) | Export the shaded engine jar to a test server. |

## Workflows

| File | Purpose |
|---|---|
| [`workflows/ci-pipeline.md`](../workflows/ci-pipeline.md) | GitHub Actions test and shading validation. |

## Docs

| File | Purpose |
|---|---|
| [`docs/wiki-sync-rules.md`](../docs/wiki-sync-rules.md) | Keep `wiki/` in sync with CLI/schema/API changes. |

## Ethics

| File | Purpose |
|---|---|
| [`ethics/safe-degradation.md`](../ethics/safe-degradation.md) | Safe fallbacks on read failures; cold-boot protection. |

## Tools

| File | Purpose |
|---|---|
| [`tools/schema-validator.json`](../tools/schema-validator.json) | Validate SQL dialects and MongoDB structures stay synchronized. |
| [`tools/yaml-profession-linter.json`](../tools/yaml-profession-linter.json) | Lint custom profession YAML files against expected keys. |
