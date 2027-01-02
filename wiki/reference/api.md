# Developer API Usage

[← Back to README](../../README.md)

This guide explains how to integrate a **new custom plugin** (for example an
economy, bank, or membership system) with **MCIdentity**. The identity system
is exposed through the pure‑Java `api`/`common` modules and the Bukkit event
layer in `bukkit`, all published to GitHub Packages.

> Looking for the full event catalog? See [Bukkit Events & Integration](bukkit-events.md).

**Contents**

1. [Dependency Import](#1-dependency-import)
2. [API Usage](#2-api-usage)
3. [Bukkit Integration](#3-bukkit-integration)
4. [Keying your data — one player is one account](#4-keying-your-data--one-player-is-one-account)
5. [Storage helpers](#5-storage-helpers)
6. [Extending MCIdentity](#6-extending-mcidentity)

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
`10.0.0`:

```groovy
// build.gradle
dependencies {
    // MCIdentity — provided by the server at runtime, so compileOnly only.
    compileOnly 'io.github.mcoriax:mcidentity-api:10.0.0'      // interfaces & models
    compileOnly 'io.github.mcoriax:mcidentity-common:10.0.0'   // MCIdentityProvider + data layer
    compileOnly 'io.github.mcoriax:mcidentity-bukkit:10.0.0'   // Bukkit events & helpers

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
Optional<IdentitySession> session = provider.getSession(player.getUniqueId());

// From storage, for offline players too.
provider.getStats(playerUuid).thenAccept(stats -> { /* stat points and nine stats */ });
provider.getStat(playerUuid, "luck").thenAccept(luck -> { /* ... */ });
```

### 2.2 Change

| Function | What it does |
|---|---|
| `updateStats(UUID, PlayerStats)` | Overwrites the stat points and nine stats. |
| `changeStats(UUID, Map<String, Integer>)` | Adds to several stats at once, all or nothing. `stat_points` works too. Empty when a value would fall below 0. |
| `addStat(UUID, String, int)` | Adds to one stat. An unknown stat changes nothing. |
| `updateHealth`, `updateEnergy`, `updateFood` `(UUID, double)` | Set a live value of an online player. |
| `isStorageEnabled(IdentityStorage)`, `setStorageEnabled(IdentityStorage, boolean)` | Whether every identity owns an `INVENTORY` or an `ENDERCHEST`. Both are off at first. |
| `openStorage(UUID, IdentityStorage, int)` | Shows an online player a page of the inventory or ender chest of their identity. |

---

## 3. Bukkit Integration

Depend on `mcidentity-bukkit` and listen to the events in
`io.github.mcoriax.mcidentity.bukkit.event`, see [Bukkit Events & Integration](bukkit-events.md).

---

## 4. Keying your data — one player is one account

A player is one account. Bind personal data to the generic account key
`(account_type, account_uuid)` with `account_type = "player"` and
`account_uuid = <player UUID>`. Other account types (a clan, a guild) keep their own
`account_type`.

Whatever an extension adds, personal data stays under this key.

---

Stats belong to the identity key a player wears, so keep data that belongs to the stats under
`IdentitySession#keyUuid()`, and data that belongs to the person under the player UUID. `createKey`, `getWornKey`,
`wearKey`, `unwearKey`, `isDropOnDeath` and `isLoaded` are functions of `MCIdentityProvider`.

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

## 6. Extending MCIdentity

MCIdentity holds only what every extension shares. An API that belongs to one feature lives in that
add-on: professions in [MCIdentityProfessions](https://github.com/MCOriax/mcidentity-professions), sigils in
[MCIdentitySigils](https://github.com/MCOriax/mcidentity-sigils).

| Function | What it does |
|---|---|
| `registerDisplay(IdentityDisplay)` | Adds text to the action bar and a tag before player names. |
| `unregisterDisplay(IdentityDisplay)` | Takes it back. Call it in `onDisable`. |
| `refreshDisplay(UUID)` | Draws an online player again at once. |

```java
provider.registerDisplay(new IdentityDisplay() {
    @Override
    public Optional<String> namePrefix(UUID playerUuid) {
        return Optional.of("[Mage]");
    }
});
```
