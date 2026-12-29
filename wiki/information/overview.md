# Project Overview

[← Back to README](../../README.md)

## Project identity

| | |
|---|---|
| **Platform** | [github.com](https://github.com) |
| **Organization** | [MCOriax](https://github.com/MCOriax) |
| **Repository** | [mcidentity](https://github.com/MCOriax/mcidentity) |
| **Website** | [mcoriax.github.io](https://mcoriax.github.io/) |

The identity system for Minecraft servers. The plugin fully supports **SpigotMC**, **PaperMC**, and **Folia**.

## What the plugin does

Every player has one character, keyed by their own player UUID, with nine **Stats**, a pool of stat points,
live health, food and energy, and on request an inventory and an ender chest of their identity.

Every other plugin binds personal data to `account_type = "player"` and `account_uuid = <player UUID>`.

When the central server backend is used, a **cold-boot login protection** check
pings the central server during pre-login and politely turns players away while a
cold-started server is still waking up.

## Scope boundary

MCIdentity holds only the identity system and what its extensions share. Everything else is an add-on:

| Add-on | Repository | Owns |
|---|---|---|
| MCIdentityProfessions | [mcidentity-professions](https://github.com/MCOriax/mcidentity-professions) | Professions, levels, EXP, effects and `/profession`. |
| MCIdentitySigils | [mcidentity-sigils](https://github.com/MCOriax/mcidentity-sigils) | Sigils shown before the name, `/sigil`. |
| MCIdentitySkills | [mcidentity-skills](https://github.com/MCOriax/mcidentity-skills) | Profession-restricted skill items. |
| MCIdentityRune | [mcidentity-rune](https://github.com/MCOriax/mcidentity-rune) | Runes, `/rune`. |
| MCIdentityCosmetic | [mcidentity-cosmetic](https://github.com/MCOriax/mcidentity-cosmetic) | Skins and auras, `/cosmetic`. |

MCIdentity stores no items: MCMultiverse or MCRealm keeps the inventory and ender chest of an identity.

## Performance and storage posture

The system is built with performance and security as top priorities. Identity data
can live in:

* **SQLite** — the default, zero-configuration local file;
* **MySQL** / MariaDB — for networks with an existing MySQL-compatible server;
* **PostgreSQL** — for networks that prefer PostgreSQL;
* **MongoDB** — document-oriented storage;
* **Central server** — the MCIdentity central REST server, sharing one
  authenticated API across a whole network.

Every backend is combined with RAM caching and fully asynchronous access, which
keeps high-population servers lag-free and data consistent across a network.
Backend selection is the `database.type` key in the settings — see
[Data Storage](../reference/database.md).

## Where to go next

| Page | For |
|---|---|
| [Key Features](features.md) | What the plugin offers, feature by feature. |
| [System Architecture](architecture.md) | Gradle modules, dependency rules, storage abstraction. |
| [Requirements](../environments/requirements.md) | What is needed to build and run. |
| [Installation & Setup](../environments/installation.md) | Getting the plugin running. |
