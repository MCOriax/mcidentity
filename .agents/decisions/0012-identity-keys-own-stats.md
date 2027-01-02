---
name: 0012 Identity Keys Own Stats
description: Stats belong to wearable key items again, and the storage records who wears each key.
tags:
  - agents/decision
date: 2027-01-02
status: accepted
related:
  - "[[0004-key-characters-by-player-uuid]]"
---

# 0012 Identity Keys Own Stats

## Context

The owner wants identity key items that own level and stats, can be traded, and can drop on death.

## Decision

- `identity_keys` owns the stats; `worn_by` is unique. Stat calls by player UUID act on the worn key, so the API keeps
  its shape. No key worn means no session and no stats. New players get no key.
- The item carries only the key UUID. The storage says who wears it, so a copied item is worth nothing extra and no
  anti-duplication is needed.
- `drop_on_death` is a row of `identity_options`, not a setting, because the owner wants it in the MCIdentity storage.

## Consequences

- Breaking: 10.0.0, no migration. Supersedes [[0004-key-characters-by-player-uuid]].
- `isLoaded` replaces `getSession` where an add-on only asks whether a player has joined.
