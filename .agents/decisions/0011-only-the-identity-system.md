---
name: 0011 Only the Identity System
description: MCIdentity holds only the identity system and the API add-ons share; professions, sigils and their APIs live in their add-ons.
tags:
  - agents/decision
date: 2026-12-30
status: accepted
related:
  - "[[0007-one-api-file]]"
  - "[[0006-professions-come-from-add-ons]]"
---

# 0011 Only the Identity System

## Context

Some servers want professions or sigils and some do not. The owner wants MCIdentity to hold only the identity system, so anyone can build an extension, and said: "If any API specific for add-ons then create it within add-ons."

## Decision

- Professions, EXP, effects and their API, events and command move to MCIdentityProfessions. Sigils are rebuilt in MCIdentitySigils.
- The core keeps the character, stats, stat points, health, food, energy and the storage of an identity.
- The core's extension API is generic: `registerDisplay`, `MCIdentityDodgeEvent`, the storage helpers.
- A third party who builds a profession depends only on MCIdentityProfessions, which brings the core along.

## Consequences

- Breaking change: 9.0.0. Skill, rune, cosmetic, backpack and profession example add-ons move to MCIdentityProfessions for the worn profession.
- [[0006-professions-come-from-add-ons]] and the profession part of [[0010-professions-and-identity-items]] now describe MCIdentityProfessions.
