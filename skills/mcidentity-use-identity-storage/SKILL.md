---
name: mcidentity-use-identity-storage
description: Opens the inventory or the ender chest that a MCIdentity identity owns, and switches them on or off from another plugin. Use it when your plugin wants to show these items or decide whether identities have them.
metadata:
  tags: agents/skill plugin/mcidentity
  updated: "2026-12-30"
---

# Use the Inventory and Ender Chest of an Identity

Every identity can own an inventory and an ender chest, apart from what the player carries. Both are off until the server switches them on.

## When to Use

- A menu or an NPC of your plugin opens the storage of the identity.
- Your plugin decides whether identities have an inventory, an ender chest or both.

Not for the items a player carries: those are the normal inventory of the server.

## Prerequisites

- MCIdentity 10.0.0 or newer, MCLibs 0.15.0 or newer, and MCMultiverse or MCRealm, which keep the items.
- The `plugin.yml` of your plugin has `softdepend: [MCIdentity]`.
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

1. Take the provider when you need it:

   ```java
   MCIdentityProvider provider = getServer().getServicesManager().load(MCIdentityProvider.class);
   ```

   It is `null` when MCIdentity is missing or disabled.

2. Switch a storage on. The two are separate, and the choice is saved in the settings of MCIdentity:

   ```java
   provider.setStorageEnabled(IdentityStorage.INVENTORY, true);
   provider.setStorageEnabled(IdentityStorage.ENDERCHEST, false);
   ```

3. Open a page for an online player:

   ```java
   provider.openStorage(player.getUniqueId(), IdentityStorage.INVENTORY, 1).exceptionally(error -> {
       getLogger().warning("The inventory did not open: " + error.getMessage());
       return false;
   });
   ```

`IdentityStorage` is in `io.github.mcoriax.mcidentity.api.model`.

## Functions

| Function of `MCIdentityProvider` | Result |
|---|---|
| `boolean isStorageEnabled(IdentityStorage)` | Whether identities have it. `false` at first. |
| `CompletableFuture<Void> setStorageEnabled(IdentityStorage, boolean)` | Completes when it is saved. It counts at once on this server, and after a restart on others that share the settings. |
| `boolean areItemsAvailable()` | `true` while MCMultiverse or MCRealm runs. Ask before you offer a storage. |
| `CompletableFuture<Boolean> openStorage(UUID, IdentityStorage, int page)` | `true` when it opened, `false` when the player was told why not. Fails when it is off, or when neither MCMultiverse nor MCRealm runs. |

## Rules

- Call `setStorageEnabled` on the server thread. Never wait for one of the futures there.
- Switching a storage off deletes nothing. The items are back when it is on again.
- The pages count from 1, and MCMultiverse or MCRealm decides how many there are.

## Verification

1. Run `/identity inventory set true`, then `/identity inventory`. A menu opens.
2. Put an item in, close it and open it again. The item is there, and your normal inventory did not change.
3. Run `/identity inventory set false`. `/identity inventory` now says that it is off.
