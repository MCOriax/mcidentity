---
name: Visual Packets
description: The refresh of the action bar, names, health and food sends a packet only for a change.
tags:
  - agents/history
date: 2026-12-25
---

# Visual Packets

- `IdentityVisuals` runs twice a second for each player. It sent the action bar every time, and it set the names again whenever the server gave a name back in another form than it was set. A tab list name goes to every player on the server.
- The action bar goes out when its text changed, and every 2 seconds to keep it on the screen. Names, health and food are set only when they differ from what the player has.

Checked: `./gradlew build` passes, with a test that counts the packets. Not run on a live server.
