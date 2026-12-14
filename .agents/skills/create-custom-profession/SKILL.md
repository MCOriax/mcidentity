---
name: create-custom-profession
description: How to write a balanced custom profession YAML file in the format ProfessionConfigLoader reads. Use when adding a default profession or drafting one for a server.
metadata:
  tags: agents/skill area/professions
  related: "add-exp-action identity-data-model"
  updated: "2026-12-14"
---

# Create Custom Profession

Outcome: a valid profession YAML file that `bukkit/ProfessionConfigLoader` loads.

## When to Use

- Adding a default profession to the platform modules, or drafting one for a server's
  `plugins/<plugin data folder>/professions/` directory.

## Prerequisites

- Defaults live in `platforms/{spigotmc,papermc,foliamc}/src/main/resources/professions/`
  (21 files, identical copies per platform). On first start `ProfessionConfigLoader`
  copies them into the plugin data folder's `professions/` and loads every `.yml` there.

## Steps

1. Set the reserved keys: `system_code`, `display_name`, `level` (`max`, `exp_up`),
   `stats_random` (a string, default `"0"`), `stats` and `skins` (a list of base64
   texture values).
2. Fill `stats` with the nine stats: `energy`, `health`, `food`, `strength`, `defense`,
   `wisdom`, `luck`, `agility`, `resilience`. Keep the total comparable to the default
   professions, with no single stat dominating.
3. Add EXP actions as the remaining top-level keys. Each must be a constant in
   `bukkit/util/ExpAction`; a missing one needs [Add EXP Action](../add-exp-action/SKILL.md) first. A value is a
   fixed amount (`20`), a range (`10~15`), or a map of level bands to amounts
   (`"1-5": 5`).
4. For a new default, add the file to all three platform modules and to the default
   list `ProfessionConfigLoader` saves.

Trimmed example from `platforms/spigotmc/src/main/resources/professions/acrobat.yml`:

```yaml
system_code: acrobat
display_name: "Acrobat"
level:
  max: 100
  exp_up: 120
stats_random: "0"
stats:
  energy: 140
  health: 80
  food: 120
  strength: 20
  defense: 10
  wisdom: 10
  luck: 25
  agility: 70
  resilience: 15
survive_fall:
  "1-5": 5
  "6-15": 20
  "16-100": 40~70
glide_elytra: 10~15
dodge_action: 20
```

## Verification

- `./gradlew build` passes, and on server start the profession loads without a warning
  from `ProfessionConfigLoader`.
