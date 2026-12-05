---
name: 0003 Adopt the Shared Gradle Convention Plugin
description: The root build uses the io.github.mcengine.build-logic convention plugin instead of copied build logic.
tags:
  - agents/decision
date: 2026-11-08
status: accepted
related:
  - "[[gradle-multi-project-rules]]"
---

# 0003 Adopt the Shared Gradle Convention Plugin

## Context

The root `build.gradle` copied build logic that the other plugin repositories also carried.

## Decision

Apply `id 'io.github.mcengine.build-logic' version '0.1.0'`, resolved from the plugin repository declared in `settings.gradle`, and keep only an `mcengineBuild { }` block for local differences. No module names a Shadow version.

## Consequences

Build wiring changes go through the `mcengineBuild` block. Published coordinates stay `io.github.mcoriax:mcidentity-{api,common,bukkit}`.

## Evidence

- `build.gradle`, `settings.gradle`
- [[2026-11-08-gradle-plugin-adoption]]
