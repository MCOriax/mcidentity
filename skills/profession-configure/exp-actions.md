# EXP Actions

These are all 73 actions that MCIdentity knows. Each key is a top-level key of the profession file. "Rewarded by" says what the action tells MCIdentity:

- **nothing**: only one value works, such as `use_totem: 50`. A map gives no EXP.
- **amount**: one value for every amount, or a map of amount ranges, such as `"1-10": 5`.
- **target**: one value for every target, or a map of targets, such as `zombie: 20`. The names are the names of Minecraft in lower case.

A target or amount that is not in the map gives nothing. Two actions can fire for one act: shearing a sheep fires `shear_entity` and `shear_sheep_color`.

Any other top-level key is an action of another plugin. It gives EXP only when that plugin awards it.

## Combat

| Key | When it gives EXP | Rewarded by |
|---|---|---|
| `deal_damage` | The player deals melee damage to a mob. Players, armor stands, tamed animals and mobs from a spawner or a spawn egg give nothing. | amount: final damage dealt |
| `kill_mob` | The player kills a mob. Players, armor stands, tamed animals and mobs from a spawner or a spawn egg give nothing. | target: entity type |
| `deal_ranged_damage` | The player deals damage to a mob with a projectile, for example a bow. Players, armor stands, tamed animals and mobs from a spawner or a spawn egg give nothing. | amount: final damage dealt |
| `critical_hit` | The player lands a critical melee hit on a mob. Players, armor stands, tamed animals and mobs from a spawner or a spawn egg give nothing. | amount: final damage dealt |

```yaml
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
```

## Defense

| Key | When it gives EXP | Rewarded by |
|---|---|---|
| `receive_damage` | The player takes damage from a mob. Falls, cactus, fire and other players give nothing. | amount: damage taken |
| `shield_block` | The player stops the damage of a mob with a shield. One reward every 5 seconds. | amount: blocked damage |
| `dodge_action` | The player evades the attack of a mob. The `agility` stat raises the chance. | nothing |

```yaml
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
```

## Gathering

| Key | When it gives EXP | Rewarded by |
|---|---|---|
| `break_ore` | The player breaks an ore block that no player placed. | target: ore material |
| `chop_tree` | The player breaks a log block that no player placed. | target: log material |
| `harvest_crop` | The player breaks a fully grown crop. | target: crop material |
| `fish_caught` | The player reels in a fish. | nothing |

```yaml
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
```

## Crafting & Processing

| Key | When it gives EXP | Rewarded by |
|---|---|---|
| `craft_item` | The player crafts an item and takes it. A craft that can be undone, such as a block from ingots, gives nothing. | target: result material |
| `smelt_furnace` | The player extracts a smelted item from a furnace. | target: result material |
| `brew_potion` | The player takes a potion out of a brewing stand. Each bottle pays once for each brewing. | nothing |

```yaml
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
```

## Interaction & Exploration

| Key | When it gives EXP | Rewarded by |
|---|---|---|
| `tame_animal` | The player tames an animal. | target: entity type |
| `breed_animal` | The player breeds two animals. | target: entity type |
| `explore_biome` | The player enters a biome for the first time. The server remembers the biomes that paid. | target: biome name |
| `heal_target` | The player heals another entity with a splash potion. | nothing |

```yaml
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
```

## Magic & Economy

| Key | When it gives EXP | Rewarded by |
|---|---|---|
| `enchant_item` | The player enchants an item at an enchanting table. | target: item material |
| `villager_trade` | The player collects the result of a villager trade. | target: result material |
| `repair_item` | The player takes a repaired or combined item out of an anvil. Only durability-bearing items qualify. | target: result material |

```yaml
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
```

## Building & Survival

| Key | When it gives EXP | Rewarded by |
|---|---|---|
| `place_block` | The player places a block. A location is rewarded only once, also after a restart, preventing the place / break / replace EXP farm. | target: block material |
| `consume_food` | The player eats a food item. Non-food consumables such as potions and milk are ignored. | target: food material |
| `shear_entity` | The player shears an entity such as a sheep. | target: entity type |

```yaml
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
```

## Advanced Exploration & Movement

| Key | When it gives EXP | Rewarded by |
|---|---|---|
| `open_loot_chest` | The player opens a naturally generated loot container. A vanilla loot table only generates once, so the reward cannot be farmed. | nothing |
| `glide_elytra` | The player starts gliding with an elytra. Rate-limited per player to prevent rapid toggle farming. | nothing |
| `survive_fall` | The player takes fall damage but survives it. | amount: survived damage amount |

```yaml
open_loot_chest: 50~80
glide_elytra: 10~15
survive_fall:
  "1-5": 5
  "5-15": 20
  "15-100": 40~70
```

## Team & Support

| Key | When it gives EXP | Rewarded by |
|---|---|---|
| `apply_buff` | The player lands a beneficial (non-healing) potion on another player. Kept distinct from `heal_target`, which covers instant healing. | nothing |

```yaml
apply_buff: 15~25
```

## Farming & Ranching

| Key | When it gives EXP | Rewarded by |
|---|---|---|
| `plant_crop` | The player plants a crop seed. A location pays again only after a fully grown crop was harvested there. | target: planted crop material |
| `strip_log` | The player strips a log with an axe. A location is rewarded only once, preventing the place / strip / break / replace farm. | target: log material |
| `milk_entity` | The player milks a grown cow, mushroom cow or goat with a bucket. One reward every 60 seconds. | target: entity type |
| `catch_entity_bucket` | The player captures an entity in a bucket, such as a fish or an axolotl. One reward every 60 seconds. | target: entity type |

```yaml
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
```

## Exploration & Travel

| Key | When it gives EXP | Rewarded by |
|---|---|---|
| `discover_structure` | The player discovers a major structure, detected through the vanilla advancement granted on entry (stronghold, nether fortress, bastion remnant). | nothing |
| `ride_vehicle` | The player starts riding a vehicle such as a boat or a minecart. Rate-limited per player. | target: vehicle entity type |
| `leash_entity` | The player leashes an entity. Rate-limited per player. | target: entity type |

```yaml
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
```

## Interaction & Art

| Key | When it gives EXP | Rewarded by |
|---|---|---|
| `play_music_disc` | The player puts a music disc into an empty jukebox. Taking it out is not rewarded. One reward every 60 seconds. | nothing |
| `dye_item` | The player dyes a sheep. Rate-limited per player. | target: dye material |
| `carve_pumpkin` | The player carves a pumpkin with shears. A location is rewarded only once. | nothing |
| `ring_bell` | The player rings a bell. Rate-limited per player. | nothing |

```yaml
play_music_disc: 10~15
dye_item:
  black_dye: 2
  cyan_dye: 4
  pink_dye: 4
carve_pumpkin: 5~8
ring_bell: 3~5
```

## Magic, Utility & Combat

| Key | When it gives EXP | Rewarded by |
|---|---|---|
| `ignite_fire` | The player ignites a fire with flint and steel. Rate-limited per player. | nothing |
| `consume_potion` | The player drinks a potion. | nothing |
| `apply_debuff` | The player lands a harmful potion on another entity. | nothing |
| `cure_zombie_villager` | The player feeds a golden apple to a weakened zombie villager, starting the cure. | nothing |

```yaml
ignite_fire: 2~4
consume_potion: 5~10
apply_debuff: 10~18
cure_zombie_villager: 100~150
```

## Engineering & Mechanics

| Key | When it gives EXP | Rewarded by |
|---|---|---|
| `place_redstone` | The player places a redstone component such as dust, a repeater, a piston, an observer, a button or a pressure plate. A location is rewarded only once, preventing the place / break / replace farm. | target: block material |
| `create_golem` | A player builds a utility golem. The Bukkit API does not attribute the build to a player, so the reward is credited to the nearest player around the spawn. | target: entity type |
| `activate_conduit` | The player places (activates) a conduit. A location is rewarded only once. | nothing |

```yaml
place_redstone:
  redstone_wire: 1
  repeater: 3
  observer: 5
  piston: 6
create_golem:
  snow_golem: 15~25
  iron_golem: 40~60
activate_conduit: 30~50
```

## Dimensions & Aquatic

| Key | When it gives EXP | Rewarded by |
|---|---|---|
| `swim_distance` | Every 10 blocks the player swims (sprint-swimming in water). Distance is accumulated per player so the reward scales with genuine travel rather than firing on every move. | nothing |
| `enter_portal` | The player travels through a nether or end portal. Rate-limited per player to stop back-and-forth farming. | target: destination environment |
| `use_totem` | A totem of undying saves the player from death. | nothing |

```yaml
swim_distance: 2~4
enter_portal:
  nether: 15~25
  the_end: 40~60
use_totem: 50~100
```

## Survival & Resilience

| Key | When it gives EXP | Rewarded by |
|---|---|---|
| `sleep_in_bed` | The player successfully lies down to sleep in a bed. Rate-limited per player. | nothing |
| `extinguish_fire` | The player extinguishes a fire block. Rate-limited per player to defeat the ignite / extinguish farm. | target: fire material |
| `survive_explosion` | The player takes block or entity explosion damage but survives it. | amount: survived damage amount |

```yaml
sleep_in_bed: 5~10
extinguish_fire:
  fire: 3
  soul_fire: 6
survive_explosion:
  "1-5": 10
  "5-15": 30
  "15-100": 60~100
```

## Special Events & Bosses

| Key | When it gives EXP | Rewarded by |
|---|---|---|
| `trigger_raid` | The player triggers a village raid, for example by entering a village while carrying Bad Omen. | nothing |
| `win_raid` | Every player credited with winning a village raid. | nothing |
| `summon_boss` | A player summons a boss such as the Wither. The reward is credited to the nearest player around the spawn. | target: entity type |

```yaml
trigger_raid: 20~40
win_raid: 150~300
summon_boss:
  wither: 200~400
```

## Specialty Farming & Pets

| Key | When it gives EXP | Rewarded by |
|---|---|---|
| `feed_pet` | The player heals one of their own tamed pets with food. A pet that is not hurt does not eat. Rate-limited per player. | target: entity type |
| `hatch_egg` | A thrown egg hatches into a chick. | nothing |
| `collect_honey` | The player bottles honey from a full beehive or bee nest with a glass bottle. Only a full hive yields honey, which the bees take real time to refill. | nothing |

```yaml
feed_pet:
  wolf: 2
  cat: 3
  parrot: 4
hatch_egg: 5~10
collect_honey: 5~10
```

## Ranching & Wildlife

| Key | When it gives EXP | Rewarded by |
|---|---|---|
| `shear_sheep_color` | The player shears a sheep. Fires alongside `shear_entity`, so configs can reward rare colors specifically. Re-shearing is gated by vanilla wool regrowth. | target: sheep's wool color |
| `shear_mushroom_cow` | The player shears a mooshroom. A mooshroom is sheared only once before it reverts to a cow, so it cannot be farmed. | nothing |
| `spawn_axolotl_bucket` | The player releases an axolotl from a bucket into the world. The companion action to `catch_entity_bucket`. One reward every 60 seconds. | nothing |
| `sniff_sniffer_egg` | A sniffer unearths an ancient seed. The dig is not attributed by the Bukkit API, so the reward is credited to the nearest player around the sniffer. | target: unearthed seed item |

```yaml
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
```

## Workstations & Economy

| Key | When it gives EXP | Rewarded by |
|---|---|---|
| `sculpt_chiseled_block` | The player cuts a chiseled block variant on a stonecutter. | target: result material |
| `use_smithing_template` | The player takes a result out of a smithing table, which always consumes a smithing template. | target: result material |
| `repair_trident` | The player takes a repaired trident out of an anvil. Kept separate from the general `repair_item` so tridents can be rewarded specifically. | nothing |
| `complete_map_fill` | The player finalizes a map by locking it at a cartography table. Locking captures a permanent snapshot of the explored map, and the glass-pane cost is the natural gate. | nothing |
| `trade_special_wandering` | The player completes a trade with a wandering trader specifically. Fires alongside `villager_trade`. | target: result material |

```yaml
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
```

## World Interaction

| Key | When it gives EXP | Rewarded by |
|---|---|---|
| `ignite_campfire` | The player lights an unlit campfire with flint and steel or a fire charge. Rate-limited per player to defeat the light / extinguish farm. | target: campfire material |
| `harvest_sweet_berries` | The player gathers berries from a ripe sweet berry bush. Gated by the vanilla bush growth stage, so it cannot be farmed by re-clicking an empty bush. | nothing |
| `brush_archaeology` | The player brushes a suspicious block. A suspicious block holds a single loot and is rewarded only once. | target: brushed block material |
| `use_ender_eye_portal` | The player places an eye of ender into an empty end portal frame. A frame is rewarded only once. | nothing |
| `plant_flower` | The player plants a flower on the ground or into a flower pot. A location is rewarded only once, preventing the place / break / replace farm. | target: flower material |
| `clean_armor_trim` | The player washes a trimmed armor piece in a cauldron. Rate-limited per player. | target: trim pattern |

```yaml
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
