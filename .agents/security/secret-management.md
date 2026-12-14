---
name: Secret Management
description: Where MCIdentity reads its secrets (publishing credentials and the central server token) and the rules for never hardcoding or logging them.
tags:
  - agents/domain
  - area/security
related:
  - "[Publish a Release](../skills/publish-release/SKILL.md)"
  - "[[central-server-rest-specs]]"
source-paths:
  - settings.gradle
  - platforms/spigotmc/src/main/resources/config.yml
  - platforms/papermc/src/main/resources/config.yml
  - platforms/foliamc/src/main/resources/config.yml
updated: 2026-12-04
---

# Secret Management

Secrets are read only from environment variables or `config.yml`, never from source.

## Sources

| Secret | Where it is read |
|---|---|
| `GITHUB_ACTOR`, `GITHUB_TOKEN` | Environment; used by `settings.gradle` to resolve the convention plugin from GitHub Packages and by publishing. |
| `central_server.token` | `config.yml` at runtime, for `database.type: central`. It must match the central server's `SERVER_API_TOKEN` value. |
| `agents.token` | `config.yml`; `global` resolves the key from MCAgents at runtime. |

## Rules and Invariants

- Never hardcode a token in source, tests, fixtures or docs. Shipped `config.yml`
  files keep `central_server.token` empty and `agents.token` as `global`.
- Never log secret values. `AbstractMCIdentityPlugin` logs the agents model on enable,
  never the key.
- Fail with a clear, non-leaking message when a required secret is missing.
