# Stats

```yaml
system_code: guardian
display_name: "Guardian"

stats:
  energy: 100
  health: 200
  food: 100
  strength: 15
  defense: 60
  wisdom: 5
  luck: 5
  agility: 10
  resilience: 50

stats_random: "100~120"
```

**MCIdentity keeps these numbers and does not give them to the player.** Wearing the guardian changes no health and no strength. Other plugins can read them: `provider.getProfession("guardian").baseStats()` gives the map, and `statsRandom()` gives the text `100~120`.

## The Values

- `stats` takes any name with a whole number. The nine names above are the stats a player has.
- `stats_random` is text. Put it in quotes. The plugin that uses it decides what it means; `"100~120"` stands for a roll from 100 to 120, and `"0"`, the default, for none.

## Where the Stats of a Player Come From

- A new player has 100 energy, 20 health, 20 food and 0 of the rest.
- Every level of a profession gives 100 stat points, which `/identity stats add` turns into stats.
- They belong to the player and stay when the profession changes.

What MCIdentity does with the stats of a player: `health`, `energy` and `food` are the maximum of the bars, `strength` is added to melee damage, and `agility` is the chance to dodge, 0.2 percent for each point up to 30 percent.

## When the Profession Itself Must Make a Player Stronger

Use an effect, see `effects.md`. A small plugin registers it, and it can read the `stats` of the profession.
