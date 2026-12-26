# Effects

An effect is something that runs as long as a player wears the profession, such as night vision or more health. MCIdentity has none built in: a plugin registers them, and the profession names them.

```yaml
system_code: cave_dweller
display_name: "Cave Dweller"

effects:
  - myplugin_night_vision
  - myplugin_haste
```

- Each entry is the id that the plugin gave the effect. Letter case does not count.
- One effect can also be written as `effects: [myplugin_night_vision]`.
- An id that no plugin registered gives one warning in the console. The profession works without it.

## When an Effect Runs

| Moment | What the effect is told |
|---|---|
| The player joins, or puts the profession on | start, with the level |
| The profession reaches a level | the new level |
| The player is alive again after a death | stop, then start |
| The player takes the profession off, changes it or quits, or the server stops | stop |

## A Plugin With an Effect

This is a whole plugin. It has `depend: [MCIdentity]` in its `plugin.yml`, and compiles with `compileOnly` against `io.github.mcoriax:mcidentity-api:8.0.0` and `io.github.mcoriax:mcidentity-common:8.0.0` from `https://maven.pkg.github.com/MCOriax/mcidentity`. That address needs a GitHub user name and a token with `read:packages`.

```java
package com.example.myplugin;

import io.github.mcoriax.mcidentity.api.effect.ProfessionEffect;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.UUID;

public final class MyPlugin extends JavaPlugin {

    @Override
    public void onEnable() {
        MCIdentityProvider provider = getServer().getServicesManager().load(MCIdentityProvider.class);
        if (provider != null) {
            provider.registerEffect(new NightVision());
        }
    }

    private static final class NightVision implements ProfessionEffect {

        @Override
        public String id() {
            return "myplugin_night_vision";
        }

        @Override
        public void onWear(UUID playerUuid, int level) {
            Player player = Bukkit.getPlayer(playerUuid);
            if (player != null) {
                player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, PotionEffect.INFINITE_DURATION, 0));
            }
        }

        @Override
        public void onRemove(UUID playerUuid) {
            Player player = Bukkit.getPlayer(playerUuid);
            if (player != null) {
                player.removePotionEffect(PotionEffectType.NIGHT_VISION);
            }
        }
    }
}
```
