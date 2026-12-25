# Changelog: 7.4.1

**Released:** 2026-12-25

Sends far fewer packets to players.

## Fixed

- The action bar, the name in chat and tab list, and the health and food bars were sent twice a second to each player, also when nothing changed. They are sent only on a change now. An unchanged action bar is sent every 2 seconds, so it does not fade out.

## Upgrading

Replace the jar and restart. Data, configuration, commands and permissions did not change.
