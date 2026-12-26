# Examples

Each block is a complete profession. Copy one, change the code and the name, and change the numbers. Save it as the setting `professions.{code}`, in one line. The gatherer below is:

```text
mclibs settings set MCIdentity professions.lumberjack {display_name: Lumberjack, level: {max: 50, exp_up: 500}, chop_tree: {oak_log: 2, birch_log: 2}}
```

A block goes into `{ }`, a list into `[ ]`. `system_code` can be left out when it is the name of the setting.

## Gatherer

Rewards by target, and one reward for the rest of the work.

```yaml
system_code: lumberjack
display_name: "Lumberjack"

level:
  max: 50
  exp_up: 400

chop_tree:
  oak_log: 2
  birch_log: 2
  spruce_log: 2
  dark_oak_log: 3
  mangrove_log: 4
  crimson_stem: 5
  warped_stem: 5
strip_log: 1
craft_item:
  stick: 1
  oak_planks: 1
  chest: 3
place_block:
  oak_sapling: 1
```

## Fighter

Rewards by mob and by damage. The ranges touch, so no hit falls between them.

```yaml
system_code: gladiator
display_name: "Gladiator"

level:
  max: 100
  exp_up: 2500

kill_mob:
  zombie: 20~30
  skeleton: 25~35
  creeper: 40~60
  enderman: 100~150
  ender_dragon: 1000~2000
  wither: 1000~2000
deal_damage:
  "0-10": 1~3
  "10-50": 5~10
  "50-1000": 20
critical_hit: 5
receive_damage:
  "0-10": 1
  "10-1000": 5
shield_block: 3
dodge_action: 10
```

## Healer

Actions without a target or amount take one reward.

```yaml
system_code: healer
display_name: "Healer"

level:
  max: 40
  exp_up: 600

heal_target: 15
apply_buff: 10
brew_potion: 12
cure_zombie_villager: 100
```

## Explorer

A few large rewards instead of many small ones.

```yaml
system_code: explorer
display_name: "Explorer"

level:
  max: 30
  exp_up: 1000

explore_biome:
  plains: 10
  desert: 15
  jungle: 30
  deep_dark: 80
  end_highlands: 120
discover_structure: 200
open_loot_chest: 40~60
enter_portal:
  nether: 20
  the_end: 50
swim_distance: 1
glide_elytra: 5
survive_fall:
  "1-5": 2
  "5-1000": 10
```

## Everything

Every field, every form of a reward, an action of another plugin (`myplugin_quest`) and an effect of another plugin.

```yaml
system_code: jack_of_all_trades
display_name: "Jack of All Trades"

level:
  max: 100
  exp_up: 1500

stats:
  energy: 100
  health: 40
  food: 40
  strength: 5
  defense: 5
  wisdom: 5
  luck: 5
  agility: 5
  resilience: 5
stats_random: "5~10"

skins:
  - "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZTEzNWExMzUwMjc4MDNiZGMzMmUyNDFjZmNkOTNhZWJjNzNjZTBhZWViZjEzY2ZlODI2ZDk2NGY2ZTcyZTQ3In19fQ=="
  - "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjE3OTJlYWQ4MzE0OWQ3MTI5YjBmNmFhZGQ4OWMxMmUwZTc3OWNmZmY0YWFiMTI2YTZhMzhiY2FjZDQ2YTljNiJ9fX0="

effects:
  - myplugin_night_vision

myplugin_quest: 250

deal_damage:
  "1-10": 2~5
  "10-50": 10~20
  "50-100": 30~50
kill_mob:
  zombie: 20~30
  skeleton: 25~35
  creeper: 40~60
  enderman: 100~150
  ender_dragon: 1000~2000
deal_ranged_damage:
  "1-10": 3~6
  "10-50": 12~22
  "50-100": 35~55
critical_hit:
  "1-10": 5~10
  "10-50": 15~25
  "50-100": 40~60
receive_damage:
  "1-10": 5~10
  "10-50": 20~40
  "50-100": 60~100
  "100-1000": 150~300
shield_block:
  "1-10": 5
  "10-50": 15~30
  "50-100": 40~70
dodge_action: 20
break_ore:
  coal_ore: 2
  iron_ore: 4
  gold_ore: 6
  diamond_ore: 20
  emerald_ore: 25
  ancient_debris: 50
chop_tree:
  oak_log: 2
  birch_log: 2
  dark_oak_log: 3
  warped_stem: 5
harvest_crop:
  wheat: 2
  carrots: 2
  potatoes: 2
  beetroots: 3
  nether_wart: 4
fish_caught: 4~8
craft_item:
  stick: 1
  iron_pickaxe: 8
  diamond_sword: 30
  enchanting_table: 50
smelt_furnace:
  cooked_beef: 3
  iron_ingot: 5
  gold_ingot: 6
  netherite_scrap: 40
brew_potion: 12
tame_animal:
  wolf: 25
  cat: 30
  llama: 30
  parrot: 35
  horse: 40
breed_animal:
  cow: 8
  sheep: 8
  turtle: 30
  panda: 40
explore_biome:
  plains: 10
  desert: 15
  jungle: 30
  deep_dark: 80
  end_highlands: 120
heal_target: 20
enchant_item:
  book: 15
  diamond_sword: 35
  netherite_chestplate: 60
villager_trade:
  emerald: 4
  experience_bottle: 12
  enchanted_book: 30
repair_item:
  iron_pickaxe: 8
  diamond_chestplate: 20
  elytra: 40
place_block:
  stone: 1
  oak_planks: 1
  quartz_block: 3
  sea_lantern: 5
consume_food:
  bread: 2
  cooked_beef: 4
  golden_carrot: 10
  enchanted_golden_apple: 50
shear_entity:
  sheep: 4
  snow_golem: 6
  mooshroom: 8
open_loot_chest: 50~80
glide_elytra: 10~15
survive_fall:
  "1-5": 5
  "5-15": 20
  "15-100": 40~70
apply_buff: 15~25
plant_crop:
  wheat: 1
  carrots: 1
  potatoes: 1
  nether_wart: 3
  torchflower_crop: 8
strip_log:
  oak_log: 2
  spruce_log: 2
  crimson_stem: 4
milk_entity:
  cow: 3
  mooshroom: 5
  goat: 8
catch_entity_bucket:
  cod: 5
  salmon: 5
  pufferfish: 8
  tadpole: 8
  tropical_fish: 12
  axolotl: 25
discover_structure: 80~150
ride_vehicle:
  boat: 3
  minecart: 4
  chest_boat: 6
leash_entity:
  cow: 4
  sheep: 4
  llama: 8
  allay: 15
play_music_disc: 10~15
dye_item:
  black_dye: 2
  cyan_dye: 4
  pink_dye: 4
carve_pumpkin: 5~8
ring_bell: 3~5
ignite_fire: 2~4
consume_potion: 5~10
apply_debuff: 10~18
cure_zombie_villager: 100~150
place_redstone:
  redstone_wire: 1
  repeater: 3
  observer: 5
  piston: 6
create_golem:
  snow_golem: 15~25
  iron_golem: 40~60
activate_conduit: 30~50
swim_distance: 2~4
enter_portal:
  nether: 15~25
  the_end: 40~60
use_totem: 50~100
sleep_in_bed: 5~10
extinguish_fire:
  fire: 3
  soul_fire: 6
survive_explosion:
  "1-5": 10
  "5-15": 30
  "15-100": 60~100
trigger_raid: 20~40
win_raid: 150~300
summon_boss:
  wither: 200~400
feed_pet:
  wolf: 2
  cat: 3
  parrot: 4
hatch_egg: 5~10
collect_honey: 5~10
shear_sheep_color:
  white: 5
  brown: 15
  light_blue: 18
  pink: 25
shear_mushroom_cow: 20~30
spawn_axolotl_bucket: 15~25
sniff_sniffer_egg:
  torchflower_seeds: 80
  pitcher_pod: 90
sculpt_chiseled_block:
  chiseled_stone_bricks: 4
  chiseled_deepslate: 5
  chiseled_quartz_block: 6
use_smithing_template:
  diamond_helmet: 10
  netherite_sword: 25
  netherite_chestplate: 30
repair_trident: 12~20
complete_map_fill: 25~40
trade_special_wandering:
  emerald: 8
  experience_bottle: 20
  enchanted_book: 40
ignite_campfire:
  campfire: 5
  soul_campfire: 8
harvest_sweet_berries: 3~5
brush_archaeology:
  suspicious_sand: 40~60
  suspicious_gravel: 50~70
use_ender_eye_portal: 30~50
plant_flower:
  dandelion: 2
  poppy: 2
  lily_of_the_valley: 5
  wither_rose: 12
clean_armor_trim:
  dune: 8
  sentry: 8
  eye: 15
  silence: 20
```
