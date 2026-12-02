---
name: Memory Index
description: Lists the MCIdentity task records, decisions and state files under .agents/memory/.
---

# Memory Index

Scope: `.agents/memory/`.
Parent: [Root Index](root-index.md).

Read this index every session and load only the rows that match the request.

| File | Purpose |
|---|---|
| [`state/repository-state.md`](../memory/state/repository-state.md) | Live state: version, stack, what is built and not, and where the agent-setup work sits. |
| [`tasks/agents-setup.md`](../memory/tasks/agents-setup.md) | Record of the six-task agent setup: build doc, orientation page, rules refresh, memory seed. |
| [`tasks/shared-instruction-adoption.md`](../memory/tasks/shared-instruction-adoption.md) | Record of the duplicate-instruction audit and what it removed. |
| [`tasks/phase-2-findings.md`](../memory/tasks/phase-2-findings.md) | Phase 2 cross-repo duplication measurements and what moved into the core. |
| [`tasks/plugin-unification.md`](../memory/tasks/plugin-unification.md) | Record of the shared release workflows, Minecraft 26.3 support, the MCAgents tools sub-project and the release-branch publish gate; closed by release 4.8.0. |
| [`tasks/agents-config.md`](../memory/tasks/agents-config.md) | Record of the `agents` block (model and token, `global` by default) resolved against MCAgents' own settings; closed by release 4.9.0. |
| [`tasks/plugin-refactor.md`](../memory/tasks/plugin-refactor.md) | Record of the `/identity` permission audit and the single-responsibility split of the largest classes; closes with release 4.11.0. |
| [`decisions/release-workflow.md`](../memory/decisions/release-workflow.md) | Why the core publishes and tags itself from `publish.yml`. |
| [`tasks/gradle-plugin-adoption.md`](../memory/tasks/gradle-plugin-adoption.md) | Record of moving the root build onto the shared `io.github.mcengine.build-logic` convention plugin; closes with release 4.11.1. |
| [`tasks/tool-permissions.md`](../memory/tasks/tool-permissions.md) | Record of giving every AI tool a permission node for MCAgents to filter by; closes with release 4.12.0. |
| [`tasks/profession-wearing.md`](../memory/tasks/profession-wearing.md) | Record of turning identities into wearable professions keyed by the player UUID; closes with release 5.0.0. |
| [`tasks/softdepend-universe.md`](../memory/tasks/softdepend-universe.md) | Record of listing MCMultiverse and MCRealm under `softdepend` in every `plugin.yml`; closes with release 5.0.1. |
