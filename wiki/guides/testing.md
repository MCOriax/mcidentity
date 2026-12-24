# Testing

[← Back to README](../../README.md)

The plugin includes unit tests in the `common`, `tools` and `bukkit` modules.

## Running Tests
To run the unit tests, use the following Gradle command:
```bash
./gradlew :common:test
```
The tests cover:
- The API (`MCIdentityProvider`): sessions, professions, effects and cooldowns
- The central server client (`MCIdentityCentralServer`), exercised against a stub HTTP server
- Data serialization and session management logic.

The `bukkit` module tests the EXP rewards and level-up math, the storage settings and
retries, and `plugin.yml`: every permission node the `/identity` command checks must be
declared there, with a description and the right default. Run them with:
```bash
./gradlew :bukkit:test
```
