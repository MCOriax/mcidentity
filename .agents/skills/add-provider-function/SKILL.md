---
name: add-provider-function
description: Steps for adding one function to MCIdentityProvider, the one API file of MCIdentity. Use when a command, a listener or another plugin needs something the provider cannot do yet.
metadata:
  tags: agents/skill area/api
  related: "0007-one-api-file module-isolation"
  updated: "2026-12-30"
---

# Add a Provider Function

Outcome: one new function in `MCIdentityProvider` that only hands the call on, with its test, docs and user skill.

## When to Use

- Another plugin needs something from MCIdentity that every add-on can share. An API of one feature belongs in its add-on.
- `bukkit` needs data or a rule from `common`. It may reach them only through the provider.

## Prerequisites

- The provider is `common/src/main/java/io/github/mcoriax/mcidentity/common/MCIdentityProvider.java`. It is the whole API and holds no logic: a function has at most one guard and one call, and its Javadoc.
- `api` and `common` never import a Bukkit, Paper or Folia type. A player is a `UUID`.
- A read from RAM returns a value or an `Optional`. Anything that touches storage returns a `CompletableFuture`, and nothing waits for it on a game thread.
- A failed read answers as empty and is logged; a failed write is logged and its future still completes.

## Steps

1. Choose the class that does the work. All are in the package of the provider:

   | Class | Holds |
   |---|---|
   | `PlayerCharacters` | Stats of a player, in RAM and storage |
   | `SessionCache` | The sessions of online players |
   | `DisplayRegistry` | The displays of add-ons |
   | `IdentityServer` | The interface for work that needs the server. `BukkitIdentityServer` in `bukkit` implements it. |

2. Write the logic there. When it needs a new query, add it to `api/.../api/db/IMCIdentityDB.java` and to every backend in `common/.../common/db` and `common/.../common/central`.
3. Add the function to the provider, for example:

   ```java
   /**
    * Gets every registered display.
    * @return The displays, in the order they came.
    */
   public List<IdentityDisplay> getDisplays() {
       return displays.all();
   }
   ```

   The Javadoc says what happens for an offline player, which thread a future completes on when that matters, and whether an event is fired.
4. Test it in the `MCIdentityProvider*Test` class in `common/src/test/java/io/github/mcoriax/mcidentity/common/` that fits, with the database mocked by `ProviderTestSupport`.
5. Update, in the same commit:
   - `skills/{skill-id}/SKILL.md`, the published skill whose job the function belongs to. Add a new folder `mcidentity-{verb}-{noun}` when it is a new job. Prove that its Java example compiles.
   - `wiki/reference/api.md`.
   - The Skills section of `AGENTS.md` when a skill was added.
6. A changed or removed function breaks other plugins. Tell the owner, and list it for the changelog.

## Verification

```bash
./gradlew :common:test
./gradlew build
```

`ArchitectureBoundaryTest` fails when a platform type got into `api` or `common`.
