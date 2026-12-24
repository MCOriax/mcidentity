---
name: mcidentity-add-effect
description: Lets another plugin add an effect to MCIdentity that runs while a player wears a profession, such as more health, a potion effect or a custom ability. Use it when a profession must change what a player can do.
metadata:
  tags: agents/skill plugin/mcidentity
  updated: "2026-12-24"
---

# Add a Profession Effect

Registers an effect with an id. Every profession that names the id runs the effect as long as a player wears the profession.

## When to Use

- A profession should make a player faster, stronger or give an ability.
- Your plugin must start something when a profession is put on, and stop it when it is taken off.

Not for EXP or levels.

## Prerequisites

- MCIdentity 7.0.0 or newer and its required plugin MCLibs on the server, with `enable: true` in `plugins/MCIdentity/config.yml`.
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
       compileOnly 'io.github.mcoriax:mcidentity-api:7.2.0'
       compileOnly 'io.github.mcoriax:mcidentity-common:7.2.0'
   }
   ```

   Never shade them into your jar.

## Steps

1. Write the effect. This one makes a player faster with every level:

   ```java
   package com.example.myplugin;

   import io.github.mcoriax.mcidentity.api.effect.ProfessionEffect;
   import org.bukkit.Bukkit;
   import org.bukkit.NamespacedKey;
   import org.bukkit.attribute.Attribute;
   import org.bukkit.attribute.AttributeInstance;
   import org.bukkit.attribute.AttributeModifier;
   import org.bukkit.entity.Player;
   import org.bukkit.inventory.EquipmentSlotGroup;

   import java.util.List;
   import java.util.UUID;

   /** Makes a player faster: 1 percent for each level of the profession. */
   public final class SwiftFeet implements ProfessionEffect {

       private final NamespacedKey key;

       public SwiftFeet(MyPlugin plugin) {
           this.key = new NamespacedKey(plugin, "swift_feet");
       }

       @Override
       public String id() {
           return "myplugin_swift_feet";
       }

       @Override
       public void onWear(UUID playerUuid, int level) {
           onRemove(playerUuid); // a server that crashed leaves the old bonus on the player
           Player player = Bukkit.getPlayer(playerUuid);
           if (player != null) {
               player.getAttribute(Attribute.MOVEMENT_SPEED).addModifier(new AttributeModifier(key, level * 0.01,
                   AttributeModifier.Operation.ADD_SCALAR, EquipmentSlotGroup.ANY));
           }
       }

       @Override
       public void onLevelChange(UUID playerUuid, int level) {
           onWear(playerUuid, level);
       }

       @Override
       public void onRemove(UUID playerUuid) {
           Player player = Bukkit.getPlayer(playerUuid);
           if (player == null) {
               return;
           }
           AttributeInstance speed = player.getAttribute(Attribute.MOVEMENT_SPEED);
           for (AttributeModifier bonus : List.copyOf(speed.getModifiers())) {
               if (bonus.getKey().equals(key)) {
                   speed.removeModifier(bonus);
               }
           }
       }
   }
   ```

2. Register it in `onEnable`:

   ```java
   package com.example.myplugin;

   import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
   import org.bukkit.plugin.java.JavaPlugin;

   public final class MyPlugin extends JavaPlugin {

       @Override
       public void onEnable() {
           MCIdentityProvider provider = getServer().getServicesManager().load(MCIdentityProvider.class);
           if (provider == null) {
               getLogger().warning("MCIdentity is disabled, so no profession has the effect.");
               return;
           }
           if (!provider.registerEffect(new SwiftFeet(this))) {
               getLogger().warning("Another plugin already has an effect with the same id.");
           }
       }
   }
   ```

3. Name the id in a profession file of the server, such as `plugins/MCIdentity/professions/runner.yml`, and restart:

   ```yaml
   system_code: runner
   display_name: "Runner"

   effects:
     - myplugin_swift_feet
   ```

   A profession that a plugin builds in Java names it with `.effect("myplugin_swift_feet")`.

## When Each Method Runs

| Method | Runs |
|---|---|
| `String id()` | When you register. The id is unique, and letter case does not count. Start it with the name of your plugin. |
| `void onWear(UUID, int level)` | When the player joins, puts the profession on, or is alive again after a death |
| `void onLevelChange(UUID, int level)` | Once for every new level. Does nothing when you leave it out. |
| `void onRemove(UUID)` | When the player quits, takes the profession off or changes it, before a restart after a death, and when MCIdentity stops |

- All of them run on the thread of the player, on SpigotMC, PaperMC and Folia. Do not wait for a database or the network in them.
- One object serves all players. Keep what belongs to a player in a `ConcurrentHashMap` with the UUID as key, and remove it in `onRemove`.
- Make `onWear` safe to run twice, and `onRemove` safe to run without `onWear`.
- For a task that repeats, start it in `onWear` and cancel it in `onRemove`.
- An exception is logged with the id, and the other effects go on.
- The order of registration does not matter. A profession can name an effect that is registered later in the start of the server.
- MCIdentity sets the health and the food of the player from its own stats all the time. Change speed, potion effects or abilities here, and never the health.

## Verification

1. Wear the profession with `/identity wear runner`. You are faster.
2. Reach the next level. The speed goes up.
3. Run `/identity unwear`. The speed is normal.
4. Wear it again, die and respawn. You are still faster.
5. The console has no line `A profession names the effect ..., but no plugin registered it.`
