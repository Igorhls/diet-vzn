# Diet VZN Edition

<img src="src/main/resources/diet_icon.png" alt="Diet VZN Edition logo" width="128" align="right">

[![CurseForge](https://img.shields.io/badge/CurseForge-Diet%20VZN%20Edition-f16436?style=flat-square)](https://www.curseforge.com/minecraft/mc-mods/diet-vzn-edition)
[![Minecraft 26.1.2](https://img.shields.io/badge/Minecraft-26.1.2-62b47a?style=flat-square)](https://www.minecraft.net/)
[![NeoForge](https://img.shields.io/badge/NeoForge-26.1-d7742f?style=flat-square)](https://neoforged.net/)
[![License: LGPL v3](https://img.shields.io/badge/License-LGPL%20v3-blue?style=flat-square)](LICENSE)

Diet VZN Edition is an unofficial port of [Diet](https://www.curseforge.com/minecraft/mc-mods/diet) to
NeoForge, maintained by Vyzon_775. The original mod was created by Illusive Soulworks.

This branch is for Minecraft 26.1.2. The version for 1.21.1 is in the
[1.21.1 branch](https://github.com/Igorhls/diet-vzn/tree/1.21.1).

It sorts food into groups and tracks how much of each one you eat. A balanced diet gives you bonuses,
and too much sugar has a cost.

## Installation

1. Install NeoForge for Minecraft 26.1.2.
2. Download the mod from [CurseForge](https://www.curseforge.com/minecraft/mc-mods/diet-vzn-edition/files/all).
3. Put the jar in the `mods` folder, on both the client and the server.

[SpectreLib](https://github.com/illusivesoulworks/spectrelib) is bundled, so there is nothing else to
install. Having it installed separately is fine too.

This mod uses the same mod ID as the original Diet, so do not install both.

## How it works

![Diet screen](https://i.ibb.co/BLYDcbT/diet-screen.png)

There are five food groups by default: fruits, grains, proteins, vegetables and sugars. Each one goes
from 0% to 100%. Eating fills the groups that the food belongs to, and they decay as you use up your
hunger bar.

Open the diet screen with the button in your inventory. There is also a key binding for it, which has
no key assigned by default.

![Diet effects](https://i.ibb.co/7vmZfpD/diet-effects.png)

Depending on the value of each group, you receive attribute changes or status effects. Hover over the
inventory button to see the ones that are active and what causes them, or over a bar in the diet screen
to see everything that the group does. The marks on the bars show where effects start or end.

## Customization

The defaults are the ones from the original Diet. Everything below can be changed with a datapack or
the config files:

| What | Where |
| --- | --- |
| Which foods belong to a group | item tag `data/diet/tags/item/<group>.json` |
| Gain, decay, color, icon, order and default value of a group | `data/<namespace>/diet/groups/<group>.json` |
| Active groups and their effects | `data/<namespace>/diet/suites/builtin.json` |
| Exact gains of a food | `data/<namespace>/diet/foods/<name>.json` |
| Death penalty, group and repeated food penalties, food overrides and overeating | `diet-server.toml` |
| Taint and balanced diet | `diet-server.toml` |
| Effects that count as taint | mob effect tag `data/diet/tags/mob_effect/taint.json` |
| Inventory button, text color and food tooltips | `diet-client.toml` |

Files in your own namespace are merged with the defaults, so you only need the values you want to
change. This makes fruits fill twice as fast:

`data/mypack/diet/groups/fruits.json`
```json
{ "gain_multiplier": 2.0 }
```

To add a group, create its JSON file and item tag, then list it in the suite:

`data/mypack/diet/suites/builtin.json`
```json
{ "groups": ["dairy"] }
```

Use `"replace": true` in a suite to discard the default groups and effects instead of adding to them.

Foods without a group get one from their recipe ingredients. Adding a food to a group tag turns that
off for the food, so tag it with every group it should have.

To take a food out of a group, use `remove` in the group tag and add the food to
`data/diet/tags/item/excluded.json`, or it gets the group back from its recipe.

To set the exact gains of a food, list it with a value from `0.0` to `1.0` for each group. Items and item
tags are accepted, and items win over tags. These values replace the calculated ones and
`foodOverrides`. Cakes and other placed foods give them on every bite:

`data/mypack/diet/foods/special.json`
```json
{
  "values": {
    "minecraft:golden_apple": { "fruits": 0.2, "sugars": 0.05 },
    "#c:foods/soup": { "vegetables": 0.1 }
  }
}
```

The [wiki of the original mod](https://github.com/illusivesoulworks/diet/wiki) has more details about
groups and effects.

## Thaumaturge

With [Thaumaturge](https://www.curseforge.com/minecraft/mc-mods/thaumaturge) installed, the taint also
affects what you eat. While you have Flux Taint:

- Every group loses 6% per minute.
- Food gives half of its usual diet gains.

A balanced diet protects you: with fruits, grains, proteins and vegetables at 50% or more, Flux Taint
lasts half as long. Set the options that start with `taint` to `0` to turn off each part.

## Commands

All commands require operator permissions.

| Command | Description |
| --- | --- |
| `/diet get <player> <group>` | Shows the value of a group |
| `/diet set <player> <group> <value>` | Sets a group, from `0.0` to `1.0` |
| `/diet add <player> <group> <value>` | Increases a group |
| `/diet subtract <player> <group> <value>` | Decreases a group |
| `/diet reset <player>` | Resets all groups to their default values |
| `/diet pause <player>` | Pauses diet tracking |
| `/diet resume <player>` | Resumes diet tracking |
| `/diet clear <player>` | Removes the attribute changes applied by the mod |
| `/diet export` | Writes the groups of every item to `logs/diet.csv` |

`/diet export` also accepts `group <group>`, `mod_id <mod>`, `uncategorized` and `trails`.

## Supported mods

Besides vanilla, the default groups include foods from these mods. The list comes from 1.21.1, so some
of them may not have a version for 26.1 yet:

Abnormals Delight, Aquaculture 2, Ars Nouveau, Artifacts, Atmospheric, Autumnity,
Brewin' And Chewin', Buzzier Bees, Corn Delight, Create, Create Confectionery,
Create Crafts & Additions, Cultural Delights, Cyclic, Ecologics, End's Delight, Ender's Delight,
Environmental, EvilCraft, Expanded Delight, Farmer's Delight, Forbidden and Arcanus,
Forestry: Community Edition, Gensokyo Delight, Gilded Ingot, Integrated Dynamics, Let's Do (Bakery, Beachparty,
Brewery, Candlelight, Farm & Charm, HerbalBrews, Meadow, Vinery and WilderNature), Mowzie's Mobs,
My Nether's Delight, Neapolitan, Ocean's Delight, Pam's HarvestCraft 2 (Crops, Food Core,
Food Extended and Trees), PneumaticCraft: Repressurized, Project: Vibrant Journeys, Quark,
Silent Gear, Supplementaries, Thaumaturge, The Undergarden, Upgrade Aquatic and Wyrmroost.

Most of this list comes from the original Diet, so a food added recently by one of these mods may be
missing. Other mods work too when their foods use the common `c:` tags or are crafted from foods that
already have a group. If something is missing, please open an issue.

## Building

Requires JDK 25.

```
./gradlew build
```

The jar is created in `build/libs`.

## Support

Report bugs and suggestions on the [issue tracker](https://github.com/Igorhls/diet-vzn/issues). Please
do not report problems with this port to the author of the original mod.

## Credits and license

- Original mod: [Illusive Soulworks](https://github.com/illusivesoulworks/diet), who you can support on
  [Ko-fi](https://ko-fi.com/C0C1NL4O)
- NeoForge port: Vyzon_775

Licensed under the [LGPL 3.0 or later](LICENSE).
