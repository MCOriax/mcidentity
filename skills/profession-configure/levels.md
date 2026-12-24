# Levels

```yaml
system_code: apprentice
display_name: "Apprentice"

level:
  max: 20
  exp_up: 200
```

- A profession starts at level 1 with 0 EXP.
- Every level costs the same: here 200 EXP. The profession cannot make later levels cost more.
- The EXP that is left after a level counts for the next one. With 190 of 200 EXP, a reward of 30 gives a level and leaves 20 EXP.
- One reward can give several levels.
- At level 20 the EXP stays 0, and the action bar shows `MAX`.
- A player keeps level and EXP of every profession. They go on where they stopped when they wear it again.

## What a Level Gives

Every level of every profession gives the player 100 stat points. The player spends them with `/identity stats add strength 10`. The points and stats belong to the player and stay when they change profession. A profession file cannot change the number of points.

## Choosing Numbers

Levels to reach the maximum: `max - 1`. EXP to get there: `(max - 1) * exp_up`.

| `max` | `exp_up` | EXP in total | With about 1000 EXP per hour |
|---|---|---|---|
| 20 | 200 | 3800 | 4 hours |
| 50 | 500 | 24500 | 25 hours |
| 100 | 10000 | 990000 | 990 hours |

## A Profession Without Levels

`exp_up: 0` keeps every player at level 1. Use it for a profession that only runs effects.

```yaml
system_code: tourist
display_name: "Tourist"

level:
  max: 1
  exp_up: 0

effects:
  - myplugin_no_damage
```

## The Base Profession

`player` is what a player wears when they wear nothing else. MCIdentity has it built in: 1 EXP for each second online, whatever is worn, and 86400 EXP per level without a maximum. A file cannot change it.
