# Changelog: 10.0.0

**Released:** 2027-01-02

## Added

- Identity keys: items that own stats and stat points. Right click to wear one, `/identity unwear` to take it off.
- `/identity key give [player] [amount]` for operators.
- `/identity drop_on_death set <true|false>`, off by default. When on, death drops the worn key.
- AI tools `mcidentity_unwear_my_key`, `mcidentity_give_key` and `mcidentity_set_drop_on_death`.
- Events `MCIdentityKeyWearEvent` and `MCIdentityKeyUnwearEvent`, and log entries for keys.

## Changed

- A player without a key has no stats and plays as in vanilla. New players get no key.
- `IdentitySession` has `keyUuid()`. `MCIdentityProvider#createPlayer` is gone.
- The central server needs `server-axum` 1.14.0 or newer.

## Upgrading

Stop the server and replace the jar. **Saved stats are not carried over.** Hand out keys afterwards.
