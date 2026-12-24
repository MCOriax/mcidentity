# Fields

Every key is optional. A file can be empty: it then is a profession with the name of the file and the defaults.

| Key | Type | Default | Meaning |
|---|---|---|---|
| `system_code` | text | the file name without `.yml` | The unique code. It is stored in lower case. |
| `display_name` | text | the code with a capital first letter | The name players see. It cannot be blank. |
| `level.max` | whole number | `100` | The highest level, at least 1. |
| `level.exp_up` | whole number | `10000` | The EXP one level costs, at least 0. |
| `stats` | map of name and whole number | none | Stats kept for other plugins. |
| `stats_random` | text | `"0"` | A stat roll kept for other plugins. |
| `skins` | list of text | none | Head textures. The menu shows the first. |
| `effects` | list of text | none | Effects of other plugins that run while the profession is worn. |
| any other key | an EXP reward | none | An action that gives EXP. |

A file with every field:

```yaml
system_code: ranger
display_name: "Ranger"

level:
  max: 60
  exp_up: 750

stats:
  energy: 120
  agility: 40
stats_random: "10~20"

skins:
  - "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZTEzNWExMzUwMjc4MDNiZGMzMmUyNDFjZmNkOTNhZWJjNzNjZTBhZWViZjEzY2ZlODI2ZDk2NGY2ZTcyZTQ3In19fQ=="

effects:
  - myplugin_swift_feet

kill_mob: 10
```

## Rules

- The code `player` belongs to MCIdentity. A file with it is skipped.
- Each code exists once. MCIdentity reads the files by name, and the first file with a code is kept.
- A code is easiest to use without spaces: `/identity wear` takes one word, and the permission is `mcoriax.mcidentity.profession.` with the code behind it. Use letters, digits and `_`.
- The display name is shown as it is written. Color codes such as `&a` are not translated.
- Write the keys of this table in lower case. `Level:` is not `level:`; it is read as an action and does nothing.
