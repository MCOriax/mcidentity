---
name: 0007 One API File
description: MCIdentityProvider holds the whole API and only delegates; other plugins get it from the services manager and may add professions, effects and EXP actions through it.
tags:
  - agents/decision
date: 2026-12-24
status: accepted
related:
  - "[[0006-professions-come-from-add-ons]]"
  - "[[identity-data-model]]"
---

# 0007 One API File

## Context

The API was spread over an interface in `api`, a provider with a static instance, a static manager for RAM state, and a method of the plugin class. An agent or developer without the source could not tell which one to use. The owner wants one file, and wants extensions to add professions, effects and more from their own jar.

## Decision

- `MCIdentityProvider` in `common` declares and documents every function. Each has at most one guard and one delegation. `ArchitectureBoundaryTest` checks it.
- `IdentityProvider`, `MCIdentityManager`, `MCIdentityProvider.instance`, `hasDatabase` and `MCIdentityPlugin#registerProfessions` are gone. No old form is kept.
- The plugin registers the provider with the services manager at the end of `onEnable`.
- What needs the server goes through `IdentityServer`, which `bukkit` implements.
- A profession file and code build the same `ProfessionDefinition` and are registered the same way, so [[0006-professions-come-from-add-ons]] still holds: the first registration wins, and server files are read first.
- Effects are a pure Java contract, `ProfessionEffect`. An effect belongs to the plugin that registers it, so a failure is logged and never stops MCIdentity.

## Consequences

- Every add-on changes how it gets the provider: major version 7.0.0.
- RAM state belongs to one provider instance, so tests need no global clean-up.
- Skills for casting stay in the mcidentity-skills add-on. Effects run only by wearing a profession.

## Evidence

- `common/.../MCIdentityProvider.java`, `common/.../ProfessionEffects.java`, `bukkit/.../BukkitIdentityServer.java`, [[2026-12-24-provider-api]]
