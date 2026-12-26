---
name: 0006 Professions Come From Add-ons
description: The core ships no profession but the built-in player; add-ons register theirs through MCIdentityPlugin, and server files win.
tags:
  - agents/decision
date: 2026-12-23
status: accepted
related:
  - "[[repository-map]]"
  - "[[identity-data-model]]"
---

# 0006 Professions Come From Add-ons

> [!note]
> The folder of files became a block of settings: [[0010-professions-and-identity-items]].

## Context

The jar carried 21 example professions and wrote them into every new data folder, so the core mixed the profession system with one server's content. The owner wants the core to do its own work only, and an extension to bring the professions.

## Options

- **An add-on copies its files into `plugins/MCIdentity/professions/`:** no API, but one plugin writes into another's folder and must run before it.
- **An add-on hands its own folder to the core:** one public method; each plugin keeps its files.
- **An add-on calls the `MCIdentityManager` setters:** already possible, but every add-on would copy the YAML reader.

## Decision

`MCIdentityPlugin#registerProfessions(File)` reads an add-on's folder with the core's own reader. A code that is already registered is kept, so the server owner's files in the core's `professions/` folder win. Storage starts one tick after enable, when every add-on has registered.

## Consequences

- A new server without an add-on has only the `player` profession; the core logs a hint.
- Servers from before 6.1.0 keep the files in `plugins/MCIdentity/professions/`, so nothing changes for them.
- `registerProfessions` is a contract with the add-ons.

## Evidence

- `bukkit/.../MCIdentityPlugin.java`, `bukkit/.../ProfessionConfigLoader.java`, [[2026-12-23-extension-professions]]
