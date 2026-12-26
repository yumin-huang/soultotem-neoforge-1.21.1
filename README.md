# Soul Totem

A Minecraft NeoForge mod that adds two totems that keep your items and experience when you die.

For Minecraft 1.21.1 and NeoForge 21.1.

| | Soul Totem | Eternal Soul Totem |
|---|---|---|
| Uses | One, then it is gone | Unlimited |
| Requirement | None | Must pass the soul trial |
| Experience lost | None | 20% |

Both keep the whole inventory, armor and offhand, and also Curios items when Curios is installed. Everything returns after respawning. All of these rules can be changed in the config file.

## Dependencies

The mod starts with only NeoForge, but almost every recipe uses items from other mods. Without them, the totems can only be obtained in creative mode or with commands.

| Mod | Version | Needed for |
|---|---|---|
| [Iron's Spells 'n Spellbooks](https://www.curseforge.com/minecraft/mc-mods/irons-spells-n-spellbooks) | 3.16.3 | Soul Totem, Arcane Essence, three of the default trial requirements |
| [Allthemodium](https://www.curseforge.com/minecraft/mc-mods/allthemodium) | 3.0.1 | Soul Totem, Overworld Essence, Nether Essence, End Essence |
| [Zoltraak: Cinematic Edition](https://www.curseforge.com/minecraft/mc-mods/frieren-flight-irons-spells) | 1.0.2 | Eternal Soul Totem, one of the default trial requirements |
| [Curios API](https://www.curseforge.com/minecraft/mc-mods/curios) | 9.5.1 | A slot for the totems, and keeping the items in Curios slots |

These mods have their own dependencies, which also need to be installed. Iron's Spells 'n Spellbooks already requires Curios. On CurseForge, Zoltraak: Cinematic Edition is listed as Frieren Flight - Iron's Spells.

## Installation

1. Download the ready-made `.jar` file from the [latest release](https://github.com/yumin-huang/soultotem-neoforge-1.21.1/releases/latest). There is nothing to build.
2. Put it in the `mods` folder, together with the mods above.
3. On a multiplayer server, install it on both the server and every client.

## How the totems work

- A totem works from either hand, the inventory, or the Soul Totem or charm slot of Curios.
- When both are carried, the Eternal Soul Totem is checked first. If the trial is failed, the Soul Totem is used instead.
- When the trial is failed, the player is told which requirements are missing and the current progress.
- When the `keepInventory` game rule is on, no totem is used.
- A dropped Eternal Soul Totem cannot be destroyed, never disappears, and is brought back if it falls into the void.

## Soul trial

The trial reads the player's own statistics. By default, all of these are required:

| Requirement | Amount |
|---|---|
| Qual, Elder Sage of Corruption | 1 |
| Ender Dragon | 1 |
| Wither | 1 |
| The Dead King | 1 |
| Echo of Tyros, First Flamebearer | 1 |
| Necromancer, Archevoker, Cryomancer, Pyromancer or Priest | 3 in total |
| Zombie, Skeleton, Creeper and Spider | 100 each |
| Distance travelled | 50,000 blocks |

Requirements for creatures from mods that are not installed are skipped. The distance includes walking, swimming, climbing, flying and riding, but not falling.

## Recipes

Each table shows the crafting table as it is, and every item must be in the position shown. In older versions of Zoltraak: Cinematic Edition, the Horn of Corruption is called Saint Quartz of Corruption.

### Soul Totem

| Left | Middle | Right |
|:---:|:---:|:---:|
| Allthemodium Ingot | Netherite Ingot | Allthemodium Ingot |
| Nether Star | Echo Shard | Nether Star |
| Allthemodium Ingot | Ancient Knowledge Fragment | Allthemodium Ingot |

### Eternal Soul Totem

| Left | Middle | Right |
|:---:|:---:|:---:|
| Horn of Corruption | Overworld Essence | Horn of Corruption |
| Ocean Essence | End Essence | Arcane Essence |
| Horn of Corruption | Nether Essence | Horn of Corruption |

### Overworld Essence

| Left | Middle | Right |
|:---:|:---:|:---:|
| Creeper Head | Skeleton Skull | Zombie Head |
| Breeze Rod | Heavy Core | Allthemodium Ingot |
| Enchanted Golden Apple | Block of Emerald | Bottle o' Enchanting |

### Nether Essence

| Left | Middle | Right |
|:---:|:---:|:---:|
| Crying Obsidian | Ghast Tear | Glowstone Dust |
| Netherite Ingot | Nether Star | Vibranium Ingot |
| Nether Wart | Blaze Rod | Magma Cream |

### End Essence

| Left | Middle | Right |
|:---:|:---:|:---:|
| End Stone | Dragon Head | Elytra |
| Shulker Shell | Dragon Egg | Unobtainium Ingot |
| Chorus Fruit | Dragon's Breath | Ender Pearl |

### Ocean Essence

| Left | Middle | Right |
|:---:|:---:|:---:|
| Glow Ink Sac | Turtle Shell | Sea Pickle |
| Trident | Conduit | Pufferfish |
| Sea Lantern | Prismarine Bricks | Sponge |

### Arcane Essence

| Left | Middle | Right |
|:---:|:---:|:---:|
| Mithril Weave | Legendary Ink | Divine Soulshard |
| The Chronicle | Energized Core | Ruined Book |
| Pyrium Ingot | Cinderous Soulcaller | Dragonskin |

## Configuration

The file is `config/soultotem-common.toml`, created the first time the game starts. The comments in the file are in Traditional Chinese.

| Option | Default | Meaning |
|---|---|---|
| `respect_keep_inventory_rule` | `true` | Do nothing when `keepInventory` is on |
| `eternal_totem_first` | `true` | Check the Eternal Soul Totem first |
| `search_locations` | main hand, offhand, inventory, Curios | Where to look for totems |
| `curios_slots` | `soul_totem`, `charm` | Curios slots to check, `*` for all |
| `keep_curios_items` | `true` | Also keep the items in Curios slots |
| `dimension_blacklist` | empty | Dimensions where totems do not work |
| `damage_type_blacklist` | empty | Causes of death where totems do not work |
| `show_messages`, `play_effects` | `true` | Chat messages, sound and particles |
| `travel_stats` | 14 statistics | What counts as distance travelled |
| `ignore_unregistered_entities` | `true` | Skip creatures from mods that are not installed |
| `show_failure_details` | `true` | List the missing requirements |
| `indestructible`, `void_rescue` | `true` | Protect a dropped Eternal Soul Totem |

Each totem also has its own section:

| Option | Soul Totem | Eternal Soul Totem | Meaning |
|---|---|---|---|
| `enabled` | `true` | `true` | Turn the totem on or off |
| `xp_loss_percent` | `0` | `20` | Experience lost, in percent |
| `consume_count` | `1` | `0` | Totems used each time, `0` for unlimited use |
| `kill_requirements` | none | see above | Creatures to kill, such as `"minecraft:zombie: 100"` |
| `min_travel_blocks` | `0` | `50000` | Distance to travel |

In `kill_requirements`, `|` adds several creatures together, `#` uses an entity tag, and `modid:*` means every creature from one mod.

## Changelog

What changed in each version is listed in [CHANGELOG.md](CHANGELOG.md).

## For developers

Only needed if you want to change the code. To play, use the download above.

With JDK 21 installed, run `./gradlew build`. The `.jar` file is saved in `build/libs`.

## License

You may download this mod and use it in your own games and servers. All other rights reserved.
