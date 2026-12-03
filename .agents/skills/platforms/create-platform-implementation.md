---
name: Create Platform Implementation
description: Ordered steps for adding a new target platform module next to SpigotMC, PaperMC and Folia and bundling it into the engine jar.
---

# Create Platform Implementation

Add a new platform module under `platforms/`. The reasons behind each step are
in [Gradle Multi-Project Rules](../../dependencies/gradle-multi-project-rules.md).

## Steps

1. **Register the module.** Add `include 'platforms:<name>'` to
   `settings.gradle` and give the module a `build.gradle`, or it is skipped.
2. **Declare dependencies.** `api`, `common` and `bukkit` as `compileOnly`, the
   server API as `compileOnly`, and `testImplementation project(':bukkit')` if
   the module has tests.
3. **Entry point.** Extend `AbstractMCIdentityPlugin` in package
   `io.github.mcoriax.mcidentity.<name>` and override `createScheduler()`.
4. **Scheduler.** Implement `PlatformScheduler` for the platform's threading
   model. For region-threaded platforms follow
   [Folia Threading Model](../../knowledge/folia-threading-model.md).
5. **Resources.** Ship the module's own `plugin.yml`, `config.yml`,
   `textures.yml` and the 21 default `professions/` files.
6. **Bundle in engine.** Add the module to engine's `implementation` list and
   its `dependsOn` loop in `platforms/engine/build.gradle`, and add the detection
   branch to `MCIdentityEnginePlugin.detectPlatform`.
7. **Boundary test.** Add a row to `PLATFORM_SOURCE_ROOTS` in
   `ArchitectureBoundaryTest`. The test passes without it while not reading the
   new module.
8. **Verify.** `./gradlew build`, then boot the engine jar on the new platform.
9. **Docs.** Update `wiki/environments/installation.md` and
   `wiki/information/architecture.md`.
