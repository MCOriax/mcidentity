# Developer API Usage

[← Back to README](../../README.md)

This guide explains how to integrate a **new custom plugin** (for example an
economy, bank, or membership system) with **MCIdentity**. The profession system
is exposed through the pure‑Java `api`/`common` modules and the Bukkit event
layer in `bukkit`, all published to GitHub Packages.

> Looking for the full event catalog? See [Bukkit Events & Integration](bukkit-events.md).

**Contents**

1. [Dependency Import](#1-dependency-import)
2. [API Usage](#2-api-usage)
3. [Bukkit Integration](#3-bukkit-integration)
4. [Keying your data — one player is one account](#4-keying-your-data--one-player-is-one-account)
5. [Storage helpers](#5-storage-helpers)
6. [Adding professions and effects](#6-adding-professions-and-effects)

---

## 1. Dependency Import

MCIdentity's library modules are published to the **GitHub Packages** Maven
registry for the repository `MCOriax/mcidentity`. GitHub Packages **always
requires authentication**, even to read public packages, so consumers must
supply a GitHub username and a Personal Access Token (classic) that has the
`read:packages` scope.

### 1.1 Configure the repository and credentials

Never hard‑code credentials in `build.gradle`. Read them from environment
variables or from your **`~/.gradle/gradle.properties`** (outside the project):

```properties
# ~/.gradle/gradle.properties
gpr.user=your-github-username
gpr.key=ghp_your_personal_access_token_with_read_packages
```

```groovy
// build.gradle
repositories {
    mavenCentral()

    maven {
        name = "MCIdentityGitHubPackages"
        url = uri("https://maven.pkg.github.com/MCOriax/mcidentity")
        credentials {
            // Falls back to the GITHUB_ACTOR / GITHUB_TOKEN env vars in CI.
            username = project.findProperty("gpr.user") ?: System.getenv("GITHUB_ACTOR")
            password = project.findProperty("gpr.key")  ?: System.getenv("GITHUB_TOKEN")
        }
    }
}
```

### 1.2 Declare the three dependencies (`compileOnly`)

MCIdentity is present on the server at runtime, so you compile against it but do
**not** bundle/shade it — use the `compileOnly` configuration for all three
artifacts. The published coordinates are group `io.github.mcoriax`, version
`7.0.0`:

```groovy
// build.gradle
dependencies {
    // MCIdentity — provided by the server at runtime, so compileOnly only.
    compileOnly 'io.github.mcoriax:mcidentity-api:8.0.0'      // interfaces & models
    compileOnly 'io.github.mcoriax:mcidentity-common:8.0.0'   // MCIdentityProvider + data layer
    compileOnly 'io.github.mcoriax:mcidentity-bukkit:8.0.0'   // Bukkit events & helpers

    // Your own server platform API (example)
    compileOnly 'org.spigotmc:spigot-api:26.4-R0.1-SNAPSHOT'
}
```

> **Changed:** these artifactIds used to be the bare module names `api`,
> `common`, and `bukkit`. Every plugin in the `io.github.mcoriax` group published
> under those same coordinates, so nothing could depend on this plugin and an
> add-on at once. The artifactId now matches the jar file name — for example
> `mcidentity-api-4.0.0.jar` resolves as `io.github.mcoriax:mcidentity-api`. The
> add-ons follow the same scheme: `mcidentity-skills-api`, `mcidentity-rune-api`,
> `mcidentity-cosmetic-api`, and so on.

### 1.3 Load order

So MCIdentity initializes before your plugin, declare it as a dependency in your
own `plugin.yml`:

```yaml
name: MyBankPlugin
main: com.example.bank.BankPlugin
version: 1.0.0
api-version: '1.20'
depend: [MCIdentity]        # use softdepend if MCIdentity is optional
```

---

## 2. API Usage

`io.github.mcoriax.mcidentity.common.MCIdentityProvider` holds the whole API. Its Javadoc
describes every function. MCIdentity registers it with Bukkit's services manager when it is
ready, before plugins that `depend` on it enable:

```java
MCIdentityProvider provider = getServer().getServicesManager().load(MCIdentityProvider.class);
if (provider == null) {
    // MCIdentity is missing, or it could not start.
    return;
}
```

> **Threading.** Every function may be called on any thread. A `CompletableFuture`
> completes on a storage thread. Go back to the player's thread (the Bukkit scheduler, or
> the entity scheduler on Folia) before you use the server API.

> **Storage failures.** MCIdentity logs them, and the `CompletableFuture` completes with the
> error. Nothing was changed then. Use `exceptionally` or `whenComplete` to react.

Everything is keyed by the **player's own UUID**. There are no identity UUIDs.

### 2.1 Read

```java
// From RAM; empty while the player is offline or loading.
Optional<String> worn = provider.getActiveProfession(player.getUniqueId());
Optional<ActiveProfessionSession> session = provider.getSession(player.getUniqueId());

// From storage, for offline players too.
provider.loadActiveProfession(playerUuid).thenAccept(code -> { /* ... */ });
provider.getProgress(playerUuid, "miner").thenAccept(progress -> { /* level and EXP */ });
provider.getStats(playerUuid).thenAccept(stats -> { /* stat points and nine stats */ });
provider.getStat(playerUuid, "luck").thenAccept(luck -> { /* ... */ });

// The professions of this server, from RAM.
List<ProfessionDefinition> all = provider.getProfessions();
ProfessionDefinition miner = provider.getProfession("miner");
```

### 2.2 Change

| Function | What it does |
|---|---|
| `setActiveProfession(UUID, String)` | Stores the worn profession and shows it to an online player. It checks no permission or cooldown and fires no event. |
| `clearActiveProfession(UUID)` | Wears the base `player` profession. |
| `awardExp(UUID, String)` | Awards what the worn profession gives for an action, also an action of your own. |
| `awardExp(UUID, String, String)` | The same for an action on a target, such as `zombie`. |
| `awardExp(UUID, int)` | Adds EXP to the worn profession. |
| `updateProgress(UUID, String, ProfessionProgress)` | Overwrites one profession's level and EXP. |
| `updateStats(UUID, PlayerStats)` | Overwrites the stat points and nine stats. |
| `changeStats(UUID, Map<String, Integer>)` | Adds to several stats at once, all or nothing. `stat_points` works too. Empty when a value would fall below 0. |
| `addStat(UUID, String, int)` | Adds to one stat. An unknown stat changes nothing. |
| `updateHealth`, `updateEnergy`, `updateFood` `(UUID, double)` | Set a live value of an online player. |
| `logAction(UUID, String, ActionType)` | Writes an `EQUIP` or `UNEQUIP` log entry. |
| `isStorageEnabled(IdentityStorage)`, `setStorageEnabled(IdentityStorage, boolean)` | Whether every identity owns an `INVENTORY` or an `ENDERCHEST`. Both are off at first. |
| `openStorage(UUID, IdentityStorage, int)` | Shows an online player a page of the inventory or ender chest of their identity. |

### 2.3 Swap cooldown

`isOnSwapCooldown`, `setSwapCooldown`, `clearSwapCooldown` and
`getRemainingSwapCooldownMillis` work on the wait between profession changes, which
`profession_swap_cooldown` sets.

---

## 3. Bukkit Integration

Depend on `mcidentity-bukkit` and listen to the events in
`io.github.mcoriax.mcidentity.bukkit.event`:

```java
public final class MinerOnlyListener implements Listener {

    @EventHandler(ignoreCancelled = true)
    public void onWear(MCProfessionEquipEvent event) {
        if (event.getProfessionCode().equals("fighter") && inPeacefulZone(event.getPlayer())) {
            event.setCancelled(true);
            event.getPlayer().sendMessage("You cannot become a fighter here.");
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onUnwear(MCProfessionUnequipEvent event) {
        // event.getProfessionCode() is the profession being taken off.
    }
}
```

Both events fire before the change and are cancellable. The full catalogue is in
[Bukkit Events & Integration](bukkit-events.md).

---

## 4. Keying your data — one player is one account

A player is one account. Bind personal data to the generic account key
`(account_type, account_uuid)` with `account_type = "player"` and
`account_uuid = <player UUID>`. Other account types (a clan, a guild) keep their own
`account_type`.

Wearing a different profession never changes the account, so a wallet, a membership or
a backpack stays the same whatever the player wears. Read the worn profession only to
gate a feature (for example a skill only miners may cast), never to choose where data
is stored.

---

## 5. Storage helpers

A plugin that keeps its own tables and offers the same `database` and `central_server`
settings as MCIdentity can use these classes instead of writing its own. They need the
MCLibs plugin, which MCIdentity requires anyway.

| Class | Module | What it does |
|---|---|---|
| `bukkit.config.DatabaseOptions` | `mcidentity-bukkit` | `read(config, dataFolder, type, defaultSqliteFile)` returns the connection settings of a `database.type`. |
| `bukkit.storage.StorageRetry` | `mcidentity-bukkit` | Repeats a storage start-up every ten seconds until it succeeds: `start()`, `isInitialized()`, `stop()`. |
| `common.db.DatabaseWorker` | `mcidentity-common` | Runs database work on its own threads: `write`, `writeOrThrow` and `readOrThrow` log a failure and complete with it, `read` answers a fallback, `shutdown()` waits for the queued work. |
| `common.central.CentralStorageClient` | `mcidentity-common` | Sends requests to the central server. A failed `write` or `readOrThrow` is logged and completes with the error, a failed `read` answers a fallback, and `close()` waits for running requests. |

All packages start with `io.github.mcoriax.mcidentity`.

```java
String type = getConfig().getString("database.type", "sqlite");
Map<String, Object> options = DatabaseOptions.read(getConfig(), getDataFolder(), type, "bank.db");
MyStorage storage = MyStorage.create(type, options);

StorageRetry start = new StorageRetry(PlatformSchedulers.create(this), getLogger(), type,
    "created the bank schema", storage::createSchema);
start.start(); // call start.stop() in onDisable
```

`PlatformSchedulers` and `PlatformScheduler` come from MCLibs
(`io.github.mcengine.mclibs.bukkit.scheduler`).

---

## 6. Adding professions and effects

Do this in your `onEnable`. MCIdentity stores all registered professions on the first tick,
when every plugin is enabled. Your plugin must list MCIdentity under `depend` or
`softdepend`.

From the settings of your plugin, in the format of [Custom Profession EXP Gain](../guides/custom-exp.md):

```java
provider.registerProfessions(getConfig().getConfigurationSection("professions").getValues(false));
```

In code, with the same content:

```java
provider.registerProfession(ProfessionDefinition.builder("angler")
    .displayName("Angler")
    .levels(50, 2000)
    .expAction("fish_caught", "10~15")
    .expAction("kill_mob", Map.of("drowned", "10", "guardian", "25"))
    .expAction("myplugin_quest", "250")
    .effect("myplugin_water_breathing")
    .build());
```

A profession that already exists is kept and yours is skipped. MCIdentity reads the
professions of its own settings first, so a server owner can replace any profession.

An action key can be your own. Call `provider.awardExp(playerUuid, "myplugin_quest")` when
it happens.

An effect runs while a player wears a profession that names it, in code or under `effects`
in the settings:

```java
provider.registerEffect(new ProfessionEffect() {
    @Override
    public String id() {
        return "myplugin_water_breathing";
    }

    @Override
    public void onWear(UUID playerUuid, int level) {
        Bukkit.getPlayer(playerUuid).addPotionEffect(
            new PotionEffect(PotionEffectType.WATER_BREATHING, PotionEffect.INFINITE_DURATION, 0));
    }

    @Override
    public void onRemove(UUID playerUuid) {
        Bukkit.getPlayer(playerUuid).removePotionEffect(PotionEffectType.WATER_BREATHING);
    }
});
```

`onWear` runs on join, when the profession is put on and after a respawn. `onRemove` runs on
quit, when it is taken off, before the restart after a respawn, and when the server stops.
`onLevelChange` runs once per level. All of them run on the player's own thread.
