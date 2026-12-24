# Changelog: 7.2.0

**Released:** 2026-12-24

MCIdentity can tell you when a newer version exists.

## Added

- `/identity version check` tells you whether a newer version of MCIdentity exists. It needs
  `mcoriax.mcidentity.command.version`, which operators have by default.
- MCIdentity makes the same check once after every server start and writes the result to the
  server log.

## Changed

- Needs MCLibs 0.5.0 or newer.
- For developers: `getAgentsSettings`, `getAgentsModel` and `getAgentsToken` moved from
  `MCIdentityPlugin` to `MCIdentityProvider`, which the services manager gives.

## Upgrading

Update MCLibs to 0.5.0 or newer together with MCIdentity, then restart. Data and existing commands
and permissions did not change. `config.yml` did not change.
