---
name: mcidentity-listen-events
description: Lets another plugin react to or stop a change in MCIdentity, spending stat points or a dodge. Use it when your plugin has its own rule for stat points, or rewards a dodge.
metadata:
  tags: agents/skill plugin/mcidentity
  updated: "2026-12-30"
---

# Listen to MCIdentity Events

Handles the two events of MCIdentity. Each one is fired before the change and can be cancelled.

## When to Use

- Your plugin must know, or must stop, that a player spends stat points.
- Your plugin rewards or blocks a dodge.

## Prerequisites

- MCIdentity 10.0.0 or newer and its required plugin MCLibs on the server.
- Java 25.
- The `plugin.yml` of your plugin has `softdepend: [MCIdentity]`, so MCIdentity starts first when the server has it.
- Your `build.gradle` has the libraries. The credentials are a GitHub user name and a token with `read:packages`, in the environment variables `GITHUB_ACTOR` and `GITHUB_TOKEN`:

   ```groovy
   repositories {
       maven {
           url = 'https://maven.pkg.github.com/MCOriax/mcidentity'
           credentials {
               username = System.getenv('GITHUB_ACTOR')
               password = System.getenv('GITHUB_TOKEN')
           }
       }
   }

   dependencies {
       compileOnly 'io.github.mcoriax:mcidentity-bukkit:10.0.1'
   }
   ```

   Never shade them into your jar.

## Steps

1. Add the listener. It must be a class of its own, because it names classes of MCIdentity:

   ```java
   package com.example.myplugin;

   import io.github.mcoriax.mcidentity.bukkit.event.MCIdentityDodgeEvent;
   import io.github.mcoriax.mcidentity.bukkit.event.MCIdentityStatAddEvent;
   import org.bukkit.event.EventHandler;
   import org.bukkit.event.EventPriority;
   import org.bukkit.event.Listener;

   public final class IdentityListener implements Listener {

       @EventHandler(ignoreCancelled = true)
       public void onStatAdd(MCIdentityStatAddEvent event) {
           if (event.getPlayer().hasPermission("myplugin.in_arena")) {
               event.setCancelled(true);
               event.getPlayer().sendMessage("Not while you fight.");
           }
       }

       @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
       public void onDodge(MCIdentityDodgeEvent event) {
           event.getPlayer().sendMessage("Dodged.");
       }
   }
   ```

2. Register it in `onEnable`, only when the server has MCIdentity:

   ```java
   if (getServer().getPluginManager().isPluginEnabled("MCIdentity")) {
       getServer().getPluginManager().registerEvents(new IdentityListener(), this);
   }
   ```

## Events

Both are in the package `io.github.mcoriax.mcidentity.bukkit.event`.

| Event | Fired before | Values |
|---|---|---|
| `MCIdentityStatAddEvent` | A player spends stat points with `/identity stats add` | `getPlayer()`, `getPlayerUuid()`, `getStatKey()`, `getAmount()` |
| `MCIdentityDodgeEvent` | A player's agility stat cancels a hit | `getPlayer()`, `getDamager()` |

- MCIdentity sends no message when you cancel. Tell the player why.
- A cancelled dodge event means the hit lands.
- A stat written in code fires no event.

## Without the Plugin

The listener is not registered, and your plugin runs as before.

## Verification

1. With the permission `myplugin.in_arena`, run `/identity stats add strength 1`. You see your message, and `/identity check` shows the old strength.
2. Start the server without MCIdentity. Your plugin starts without an error.
