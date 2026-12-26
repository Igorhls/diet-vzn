# Changelog

Changes in Diet VZN Edition, for Minecraft 1.21.1. The history of the original mod is in the
[Diet repository](https://github.com/illusivesoulworks/diet/blob/1.20.x/CHANGELOG.md).

## [3.0.1+1.21.1] - 2026.12.25
### Changed
- SpectreLib is now bundled as the official library (0.17.2) instead of a copy of its source code
- Diet gain is back to the original Diet values. Food was giving almost twice the intended amount, so
  diet bars now fill more slowly than in previous versions of this port
### Fixed
- Fixed the game not launching when SpectreLib is also installed separately
- Fixed raw and cooked fish not counting as proteins
- Fixed common item tags that do not exist on NeoForge, and restored missing entries for MineColonies,
  Croptopia, Peculiars and Meet Your Fight
- Fixed the `order` option of food groups being ignored
- Fixed the inventory screen receiving a null button when `addButton` is disabled
- Fixed missing descriptions in the config files and the server config screen
- Removed debug messages logged every time the diet screen is opened
