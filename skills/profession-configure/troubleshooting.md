# Troubleshooting

## Lines in the Console

| Line | Reason | What to do |
|---|---|---|
| `Loaded profession config for: Miner (miner)` | The file works. | Nothing |
| `Skipped ...: the profession miner already exists.` | Another file or plugin has the same `system_code`, or the code is `player`. | Use another code, or remove one of the two. |
| `Skipped ...: while parsing a block mapping ...`, or a similar text with a line number | The file is not valid YAML. The most common reasons are a tab, a missing quote and a wrong number of spaces. | Fix the line that the text names. Use spaces, never tabs. |
| `Skipped ...: the code is blank` | `system_code` or an entry of `effects` is empty. | Fill it in or remove it. |
| `Skipped ...: the display name of miner is blank` | `display_name` is `""`. | Fill it in or remove it. |
| `Skipped ...: the maximum level of miner is below 1: 0` | `level.max` is too low. | Use 1 or more. |
| `Skipped ...: the EXP per level of miner is below 0: -1` | `level.exp_up` is negative. | Use 0 or more. |
| `Invalid EXP configuration value: 10-15` | A player did the action, and its reward is not a whole number or a range with `~`. | Write `10~15`. |
| `A profession names the effect x, but no plugin registered it.` | The plugin with the effect is missing or disabled, or the id has a typing error. | Install the plugin, or remove the id from `effects`. |
| `The profession effect x failed` | The code of the effect has a bug. The text below it shows where. | Tell the author of that plugin. |
| `No professions are configured. ...` | The folder `professions` is empty, and no plugin brings professions. | Add a file. |
| `Plugin is disabled in config.yml. ...` | `enable` is `false`. | Set `enable: true` in `plugins/MCIdentity/config.yml` and restart. |

## No Line for the File

- The file is not in `plugins/MCIdentity/professions/`, or it is in a folder inside it.
- The name does not end with `.yml`. `.yaml` and `.YML` are not read.
- The server was not restarted.

## The Player Cannot Wear It

| Message | What to do |
|---|---|
| `Error: Profession 'x' does not exist!` | Use the `system_code`, not the display name. |
| `You do not have permission to wear that profession!` | Give the player `mcoriax.mcidentity.profession.x`. |
| `You must wait ... before changing profession!` | Wait, or lower `profession_swap_cooldown` in `config.yml`. |

## An Action Gives No EXP

There is no message for these cases, because an unknown key can belong to another plugin.

1. The player wears another profession. Check it with `/identity check`.
2. The key has a typing error. Compare it with `exp-actions.md`.
3. The target is not in the map. `iron_ore` and `deepslate_iron_ore` are two targets.
4. The amount falls between two ranges. See "By Amount" in `exp-values.md`.
5. The action has a map but is rewarded by nothing, or has targets where it needs amounts. The tables in `exp-actions.md` show which is right.
6. The action waits a few seconds before it counts again, or counts a place only once. This stops players who repeat it for EXP.
7. The victim is a player. MCIdentity takes the damage from the victim's own health, so `deal_damage`, `deal_ranged_damage` and `critical_hit` see an amount of 0.
8. The profession is at its maximum level. The EXP stays 0.
