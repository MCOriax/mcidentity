# EXP Values

An action has one reward, or a map with a reward for each target or amount.

## A Reward

| Written as | Gives |
|---|---|
| `20` | 20 EXP |
| `10~15` | A random whole number from 10 to 15, both possible |
| `0` | Nothing |

```yaml
system_code: values_simple
display_name: "One Reward"

dodge_action: 20
glide_elytra: 10~15
kill_mob: 5
```

`kill_mob: 5` gives 5 EXP for every kind of mob.

## By Target

The keys are the targets of the action, such as a mob, a block or an item. Use the Minecraft name without `minecraft:`. Letter case does not count.

```yaml
system_code: values_target
display_name: "By Target"

kill_mob:
  zombie: 20
  creeper: 40~60
break_ore:
  coal_ore: 2
  deepslate_coal_ore: 2
```

A target that is not in the map gives nothing. There is no key for "everything else": either name every target, or use one reward for all.

## By Amount

An action with an amount, such as damage, takes ranges as keys. Put them in quotes.

```yaml
system_code: values_amount
display_name: "By Amount"

receive_damage:
  "0-10": 5
  "10-50": 20~40
  "50-1000": 100
survive_fall:
  "1~5": 5
  "5~100": 25
deal_damage:
  "7": 77
```

- `"1-5"` and `"1~5"` mean the same. Both ends belong to the range.
- Amounts can lie between whole numbers, such as 10.5 damage. Let the next range start where the last one ends, as above. With `"0-10"` and `"11-50"`, 10.5 damage gives nothing.
- When two ranges hold the amount, the first in the file counts: 10 damage gives 5 EXP above.
- Use whole numbers in the keys. The dot in a key such as `"1.5~3"` means something else in this file format, and the range does not work.
- One number, such as `"7"`, holds only exactly 7.

## Together

Every action has its own form, and a file can mix them.

```yaml
system_code: values_mixed
display_name: "All Together"

fish_caught: 4~8
kill_mob:
  drowned: 15
  guardian: 25~35
survive_explosion:
  "1-10": 10
  "10-100": 50~80
```

## What Does Not Work

| Written as | What happens |
|---|---|
| `10-15` as a reward | A warning, and no EXP. The `-` is only for keys; write `10~15`. |
| `2.5` | A warning, and no EXP. Rewards are whole numbers. |
| `15~10` | No EXP. The smaller number comes first. |
| `-5` | No EXP. An action cannot take EXP away. |
| A map for an action that is rewarded by nothing, such as `use_totem` | No EXP |
| Targets for an action with an amount, or ranges for one with a target | No EXP |
| A map inside a map, such as levels inside targets | A warning, and no EXP. A map has one level. |
| A different reward at a higher profession level | Not possible in a file |
