---
name: mcidentity-change-health
description: Lets another plugin heal, feed or hurt a player whose health, food and energy MCIdentity manages, and spend energy for abilities. Use it when your plugin heals players or needs energy, because MCIdentity overwrites the health that Bukkit sets.
metadata:
  tags: agents/skill plugin/mcidentity
  updated: "2026-12-25"
---

# Change Health, Food and Energy

Sets what an online player has left of health, food and energy. MCIdentity keeps its own values and writes the hearts and the food bar of the game from them, so `player.setHealth` and `player.setFoodLevel` do not last. Healing potions, regeneration and golden apples work, because they go through the healing event of the server.

## When to Use

- A potion, a healer or an arena of your plugin fills up the health or the food of a player.
- An ability of your plugin costs energy.

Not for the maximum of health, food or energy: those are stats.

## Prerequisites

- MCIdentity 7.0.0 or newer and its required plugin MCLibs on the server.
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
       compileOnly 'io.github.mcoriax:mcidentity-api:7.4.1'
       compileOnly 'io.github.mcoriax:mcidentity-common:7.4.1'
   }
   ```

   Never shade them into your jar.

## Steps

1. Add this class:

   ```java
   package com.example.myplugin;

   import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
   import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
   import org.bukkit.Bukkit;
   import org.bukkit.attribute.Attribute;
   import org.bukkit.entity.Player;

   import java.util.Optional;
   import java.util.UUID;

   /** Changes health and energy. The only class of this plugin that names MCIdentity. */
   public final class LiveValues {

       private LiveValues() {
       }

       /** MCIdentity, or null on a server without it. */
       private static MCIdentityProvider provider() {
           return Bukkit.getPluginManager().isPluginEnabled("MCIdentity")
               ? Bukkit.getServicesManager().load(MCIdentityProvider.class)
               : null;
       }

       /** Heals a player, with or without MCIdentity. Call it on the thread of the player. */
       public static void heal(Player player, double amount) {
           UUID uuid = player.getUniqueId();
           MCIdentityProvider provider = provider();
           Optional<ActiveProfessionSession> session = provider == null ? Optional.empty() : provider.getSession(uuid);
           if (session.isEmpty()) {
               double full = player.getAttribute(Attribute.MAX_HEALTH).getValue();
               player.setHealth(Math.min(full, player.getHealth() + amount));
               return;
           }
           double maximum = session.get().stats().getHealth();
           provider.updateHealth(uuid, Math.min(maximum, session.get().currentHealth() + amount));
       }

       /** Spends energy. False when the player has too little; nothing is spent then. */
       public static boolean spendEnergy(UUID player, double cost) {
           MCIdentityProvider provider = provider();
           if (provider == null) {
               return true;
           }
           Optional<ActiveProfessionSession> session = provider.getSession(player);
           if (session.isEmpty() || session.get().currentEnergy() < cost) {
               return false;
           }
           provider.updateEnergy(player, session.get().currentEnergy() - cost);
           return true;
       }

       /** Fills up health, food and energy, for example at the start of a round. */
       public static void fillUp(UUID player) {
           MCIdentityProvider provider = provider();
           if (provider != null) {
               provider.restoreCurrentValues(player);
           }
       }
   }
   ```

   Only this class names MCIdentity. The check of the plugin comes first, because the classes of MCIdentity do not exist on a server without it.

2. Use it for an ability: `if (LiveValues.spendEnergy(player.getUniqueId(), 20)) { dash(player); }`

3. Give energy back yourself. MCIdentity heals 1 percent of the health every five seconds, and it never refills energy on its own except after a death.

## Functions

| Function of `MCIdentityProvider` | What it does |
|---|---|
| `void updateHealth(UUID, double)` | Sets the health, from 0 to `stats().getHealth()` |
| `void updateFood(UUID, double)` | Sets the food, from 0 to `stats().getFood()` |
| `void updateEnergy(UUID, double)` | Sets the energy, from 0 to `stats().getEnergy()` |
| `void restoreCurrentValues(UUID)` | Sets all three to the maximum |
| `Optional<ActiveProfessionSession> getSession(UUID)` | What the player has now: `currentHealth()`, `currentFood()`, `currentEnergy()` |

- They do nothing for a player who is offline or still loading.
- They return at once, can be called from any thread, and the bars of the player follow within a moment.
- Keep your values from 0 to the maximum yourself.
- Reading and writing are two steps. Do both on the thread of the player, so that two abilities cannot spend the same energy.
- To hurt a player, call `player.damage(amount)`. It works as always, and a player can die from it. `updateHealth(player, 0)` kills nobody: the session then takes the health back from the hearts.
- The values stay when a player leaves and joins the same server again. On another server the player has what they had there.

## Without the Plugin

`heal` uses the health of the game, an ability costs nothing, and `fillUp` does nothing.

## Verification

1. Take damage, then heal with your plugin. The hearts stay filled.
2. Use the ability until the action bar shows no energy. The next use is refused.
3. Start the server without MCIdentity. Healing works, and your plugin starts without an error.
