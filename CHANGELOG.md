# Changelog

Changes in Diet VZN Edition. The history of the original mod is in the
[Diet repository](https://github.com/illusivesoulworks/diet/blob/1.20.x/CHANGELOG.md).

Issue numbers refer to the original repository.

## [1.1.0+26.1.2] - 2026.12.26
### Added
- Added support for [Thaumaturge](https://www.curseforge.com/minecraft/mc-mods/thaumaturge):
  - Its foods have groups
  - Flux Taint slowly lowers every diet group and halves what you gain from food
  - Flux Taint lasts half as long with fruits, grains, proteins and vegetables at 50% or more
- Added server options for each part of it: `taintDietLoss`, `taintGainPenalty`,
  `taintDurationReduction`, `balancedDietMinimum` and `balancedDietGroups`
- Added the `diet:taint` mob effect tag, to give other effects the same behavior
- The diet tooltips now say what causes each effect. Hover over a bar in the diet screen to see what the
  group does, active or not ([#53](https://github.com/illusivesoulworks/diet/issues/53))
- Added marks on the bars of the diet screen where effects start or end
- Added datapack files with exact values for each food, in `data/<namespace>/diet/foods`
  ([#103](https://github.com/illusivesoulworks/diet/issues/103))
- Added the `repeatedFoodPenalty` and `repeatedFoodHistory` server options, to gain less from eating the
  same food again. Off by default ([#207](https://github.com/illusivesoulworks/diet/issues/207))
- Added food groups for the grapes and cucumber from Gensokyo Delight
  ([#226](https://github.com/illusivesoulworks/diet/issues/226))
- Added a message when the diet starts to cause a harmful effect, with the groups behind it. It can be
  turned off with the new `warnHarmfulEffects` server option
  ([#166](https://github.com/illusivesoulworks/diet/issues/166), [#178](https://github.com/illusivesoulworks/diet/issues/178))
- Added the `diet:excluded` item tag for foods that should not get groups from their recipe, needed to
  take a food out of a group ([#227](https://github.com/illusivesoulworks/diet/issues/227))
### Changed
- New logo
- Food tooltips show the gain with the current penalties
- Effects from the diet now show their icon on the screen
- Bonuses from the diet are no longer saved with the player, so they do not stay after the mod is removed
### Fixed
- Fixed food not counting when another mod feeds it to the player
- Fixed cakes and other placed foods not counting after returning from the End
- Fixed players going back to the default suite after dying or rejoining
- Fixed the diet dropping at once after `/diet resume` or leaving creative mode
- Fixed the diet button missing from the Curios inventory
  ([#194](https://github.com/illusivesoulworks/diet/issues/194))
- Fixed a datapack file or a `foodOverrides` entry with an invalid name breaking everything else. It is
  now skipped with an error in the log
- Fixed the missing text of `/diet subtract`

## [1.0.3+26.1.2] - 2026.12.26
First version for Minecraft 26.1.2, with the same features as 1.0.3 for 1.21.1.
### Added
- Added food groups for undergar fillets from The Undergarden
### Changed
- Requires NeoForge 26.1.2 or later. SpectreLib is still bundled, now 0.21.0
- The diet screen has its own background texture, because the game no longer has the one it used
- Attributes lost their `generic.` prefix in the game, such as `minecraft:max_health`. Suites made for
  1.21.1 still work with the old names, and so do players from 1.21.1 worlds

## [1.0.3+1.21.1] - 2026.12.26
### Added
- Added food groups for maple syrup from Ecologics, which also makes its cookies, pies and other foods
  made with it count as sugars
### Fixed
- Fixed the gloomgourd pie from The Undergarden not counting as vegetables

## [1.0.2+1.21.1] - 2026.12.26
### Added
- Added a `showFoodTooltips` client option to turn off the diet groups in food tooltips
  ([#209](https://github.com/illusivesoulworks/diet/issues/209))
- Added an `allowOvereating` server option, disabled by default, so that food eaten with a full hunger
  bar also counts ([#151](https://github.com/illusivesoulworks/diet/issues/151))
- Added food groups for Brewin' And Chewin', End's Delight, Expanded Delight, My Nether's Delight,
  Ocean's Delight and the Let's Do mods (Bakery, Beachparty, Brewery, Candlelight, Farm & Charm,
  HerbalBrews, Meadow, Vinery and WilderNature)
- Added Brazilian Portuguese translation
### Changed
- `hideTooltipsUntilEaten` no longer hides tooltips from players in creative mode
  ([#212](https://github.com/illusivesoulworks/diet/issues/212))
### Fixed
- Fixed a crash when eating food from a group that is not in the player's suite
  ([#177](https://github.com/illusivesoulworks/diet/issues/177),
  [#195](https://github.com/illusivesoulworks/diet/issues/195)). These groups are no longer shown in
  tooltips either
- Fixed food eaten directly from blocks of other mods, such as pies from Farmer's Delight, not counting
- Fixed some foods, such as pie slices, randomly having no food groups after opening a world
- Fixed the missing name of the natural regeneration attribute

## [1.0.1+1.21.1] - 2026.12.26
### Changed
- SpectreLib is now bundled as the official library (0.17.2) instead of a copy of its source code
- Diet gain is back to the original Diet values. Food was giving almost twice the intended amount, so
  diet bars now fill more slowly than in 1.0
### Fixed
- Fixed the game not launching when SpectreLib is also installed separately
- Fixed raw and cooked fish not counting as proteins
- Fixed common item tags that do not exist on NeoForge, and restored missing entries for MineColonies,
  Croptopia, Peculiars and Meet Your Fight
- Fixed the `order` option of food groups being ignored
- Fixed the inventory screen receiving a null button when `addButton` is disabled
- Fixed missing descriptions in the config files and the server config screen
- Removed debug messages logged every time the diet screen is opened
