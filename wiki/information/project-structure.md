# Project Structure

[← Back to README](../../README.md)

How the build is put together. For what each module does at runtime see
[System Architecture](architecture.md).

## Modules

```
api  ←  common  ←  bukkit  ←  platforms:engine
                     ↑
                   tools
```

| Module | Holds | Published |
|---|---|---|
| `api` | Pure Java contracts and models. | `mcidentity-api` |
| `common` | Pure Java data layer: storage backends, session cache, provider. | `mcidentity-common` |
| `tools` | Pure Java MCAgents tool definitions. | no |
| `bukkit` | The shared platform core: lifecycle, commands, listeners, events, menus. | `mcidentity-bukkit` |
| `platforms:engine` | `plugin.yml`, `config.yml`, `textures.yml`, the default `professions/` and the shaded jar. | no |

A module may use the ones to its left, never the ones to its right. `api`, `common` and
`tools` never see a Minecraft type, so they are tested without a server. Every package sits
under `io.github.mcoriax.mcidentity`, with one subpackage per module.

`mcidentity-bukkit` exposes `mcidentity-common`, which exposes `mcidentity-api`, so a
plugin that builds on MCIdentity needs only the highest one it uses.

## Build

The [MCEngine convention plugin](https://github.com/MCEngine/gradle-plugin) in the root
`build.gradle` supplies the Java 25 toolchain, the server APIs, JUnit, publishing and the
shaded jar. A module's own `build.gradle` lists only the dependencies it adds. The plugin
comes from the Gradle Plugin Portal, so a build needs no login for it.

| Command | Result |
|---|---|
| `./gradlew build` | Compiles and tests every module and builds the jar. |
| `./gradlew :platforms:engine:shadowJar` | Builds only the jar. |

The jar is `platforms/engine/build/libs/MCIdentity-{version}.jar`. It is the only artifact
to install, and it runs on SpigotMC, PaperMC and Folia. The PostgreSQL and MongoDB drivers
are not inside: the server downloads them from the `libraries:` list in `plugin.yml`.

`ArchitectureBoundaryTest` in `common` reads the sources of `bukkit` and `platforms:engine`
and fails the build when one of them names a storage class instead of going through
`MCIdentityProvider`.

The Gradle wrapper pins the Gradle version and downloads a Java 25 JDK when none is
installed. Always build with `./gradlew`.
