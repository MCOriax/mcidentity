---
name: mcidentity-show-display
description: Lets another plugin add text to the action bar of MCIdentity and a tag before a player's name. Use it when your plugin wants to show something about a player without fighting MCIdentity for the action bar.
metadata:
  tags: agents/skill plugin/mcidentity
  updated: "2026-12-30"
---

# Show Text Through MCIdentity

Registers an `IdentityDisplay`. MCIdentity asks it about twice a second for every online player.

## When to Use

- Your plugin shows a value on the action bar, such as mana or a rank.
- Your plugin puts a tag before player names in chat and in the tab list.

## Prerequisites

- MCIdentity 10.0.0 or newer and its required plugin MCLibs on the server.
- Java 25.
- The `plugin.yml` of your plugin has `depend: [MCIdentity]`.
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
       compileOnly 'io.github.mcoriax:mcidentity-api:10.0.0'
       compileOnly 'io.github.mcoriax:mcidentity-common:10.0.0'
   }
   ```

   Never shade them into your jar.

## Steps

1. Register in `onEnable`:

   ```java
   MCIdentityProvider identity = getServer().getServicesManager().load(MCIdentityProvider.class);
   display = new IdentityDisplay() {
       @Override
       public Optional<String> actionBar(UUID player) {
           return Optional.of("Mana: " + mana(player));
       }

       @Override
       public Optional<String> namePrefix(UUID player) {
           return Optional.of("[Mage]");
       }
   };
   identity.registerDisplay(display);
   ```

2. Unregister in `onDisable`: `identity.unregisterDisplay(display);`

3. After a value changes, `identity.refreshDisplay(player)` draws it at once.

## Rules

- Both functions are optional. Return `Optional.empty()` to add nothing.
- They are called on any thread and often, so answer from RAM and never block.
- Texts may hold legacy colour codes.

## Without the Plugin

With `depend: [MCIdentity]` your plugin does not load. Use `softdepend` and keep this code in a class of its own when MCIdentity is optional.

## Verification

1. Join. The action bar shows your text before the health, and your tag is before your name in the tab list.
