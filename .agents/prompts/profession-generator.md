---
name: Profession Generator
description: Prompt for generating a balanced custom profession YAML file in the format ProfessionConfigLoader reads.
---

# Profession Generator

A prompt for drafting a custom profession file. The format is the one
`bukkit/ProfessionConfigLoader` reads; the 21 defaults live in
`platforms/*/src/main/resources/professions/`.

## Format facts

* Reserved keys: `system_code`, `display_name`, `level` (`max`, `exp_up`),
  `stats`, `stats_random` (a string, default `"0"`) and `skins` (a list of
  base64 texture values).
* `stats` holds the nine stats: `energy`, `health`, `food`, `strength`,
  `defense`, `wisdom`, `luck`, `agility`, `resilience`.
* Every other top-level key is an EXP action and must be a constant in
  `bukkit/util/ExpAction`. A value is a fixed amount (`20`), a range (`10~15`),
  or a map of level bands to amounts (`"1-5": 5`).

## Prompt

> Generate a custom profession YAML file for the theme `{THEME}`.
> - Use only the reserved keys above plus EXP action keys from
>   `bukkit/util/ExpAction`.
> - Keep the `stats` total comparable to the default professions; no single
>   stat dominates.
> - Output valid YAML only, no prose.
>
> Example (`acrobat.yml`, trimmed):
> ```yaml
> system_code: acrobat
> display_name: "Acrobat"
> level:
>   max: 100
>   exp_up: 120
> stats_random: "0"
> stats:
>   energy: 140
>   health: 80
>   food: 120
>   strength: 20
>   defense: 10
>   wisdom: 10
>   luck: 25
>   agility: 70
>   resilience: 15
> skins:
>   - "<base64 texture value>"
> survive_fall:
>   "1-5": 5
>   "6-15": 20
>   "16-100": 40~70
> glide_elytra: 10~15
> dodge_action: 20
> ```

Check the output with the `yaml_profession_linter` tool
(`.agents/tools/yaml-profession-linter.json`) before committing.
