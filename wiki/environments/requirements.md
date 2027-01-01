# Requirements

[← Back to README](../../README.md)

This document lists what the **MCOriax Identity Plugin** needs to build and run
(runtime requirements), what it is responsible for doing (functional
requirements), and the qualities it must uphold (non functional requirements).
See [System Architecture](../information/architecture.md) for how these are implemented and
[Data Storage](../reference/database.md) for backend configuration.

**Contents**

1. [Runtime requirements](#1-runtime-requirements)
2. [Build requirements](#2-build-requirements)
3. [Functional requirements](#3-functional-requirements)
4. [Non functional requirements](#4-non-functional-requirements)
5. [Out of scope](#5-out-of-scope)

---

## 1. Runtime requirements

| Requirement | Detail |
|---|---|
| **Server platform** | A **SpigotMC**, **PaperMC**, or **Folia** server on the `26.3` or `26.4` API line. |
| **Java** | **Java 25** or newer on the server. |
| **Plugins** | **MCLibs** 0.14.0 or newer, always. **MCAgents** 9.0.0 or newer only for the AI tools. |
| **Database** | None by default — **SQLite** is a zero configuration local file. **MySQL**/MariaDB, **PostgreSQL**, **MongoDB**, or a reachable **MCIdentity central server** ([`server-axum`](https://github.com/MCEngine/server-axum)) are required only when configured as the backend. |
| **Drivers** | The SQLite and MySQL JDBC drivers ship with the server platforms. MCLibs brings the PostgreSQL driver and the MongoDB client; the server downloads them on the first start. |

This repository is a plugin extension for those servers — it is not a standalone
application.

---

## 2. Build requirements

| Requirement | Detail |
|---|---|
| **Gradle** | Use the bundled Gradle wrapper (`./gradlew`); it provisions its own **JDK 25** toolchain, so no system JDK 25 is required to build. |
| **Multi project build** | The build is a Gradle multi project defined in `settings.gradle`; modules are `api`, `common`, `tools` and `bukkit`. |
| **GitHub Packages login** | The build reads the MCLibs libraries from GitHub Packages with `GITHUB_ACTOR` and a `GITHUB_TOKEN` that has the `read:packages` scope. |
| **Publishing (optional)** | The `api`, `common`, and `bukkit` library modules publish to GitHub Packages, which reads the `GITHUB_ACTOR` and `GITHUB_TOKEN` environment variables. See [Environment Variables](env.md). |

---

## 3. Functional requirements

- **Identity.** Every player has one character, keyed by their own UUID, with nine stats, stat points and
  live health, food and energy.
- **Commands and permissions.** Every `/identity` subcommand has its own permission node.
- **Selectable storage.** Identity data lives in SQLite (default), MySQL,
  PostgreSQL, MongoDB, or the MCIdentity central server, all behind one
  `IMCIdentityDB` contract.
- **Cold boot login protection.** With the `central` backend, the plugin pings
  the central server's `/health` route during pre login to wake a suspended
  deployment and refuse joins until data is reachable.
- **Third party API.** A central `MCIdentityProvider` plus custom Bukkit events
  let other plugins integrate with the identity system.

The full feature list is in [Key Features](../information/features.md); commands are in
[Commands](../reference/commands.md).

---

## 4. Non functional requirements

- **Multi platform.** One codebase runs on SpigotMC, PaperMC, and Folia,
  including native compatibility with Folia's regionized scheduler.
- **Performance.** Every storage operation runs asynchronously off the main game
  thread and is combined with RAM caching, keeping high population servers lag
  free.
- **Resilience.** A storage failure is logged and never crashes gameplay. A read or
  write that failed never replaces stored data,
  Storage start-up retries automatically.
- **Security.** Administrative commands are permission gated, stat identifiers
  are validated against a fixed allow list, and central server calls are signed
  with an issued key and use HTTPS.
- **Portability.** The SQLite schema matches the central server's, so a database
  file can move between a game server and a central deployment.

---

## 5. Out of scope

- The plugin does not host the shared database itself; the central server
  ([`server-axum`](https://github.com/MCEngine/server-axum)) owns that
  when the `central` backend is used.
- Professions, sigils, skills, runes and cosmetics are **out of scope**. Each is an add-on of its own.
- The inventory and ender chest of an identity need MCMultiverse or MCRealm, which
  keep the items.
