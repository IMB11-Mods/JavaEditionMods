# Changelog

## [3.1.0] - 2026-12-24

No changelog provided.

## [3.0.1] - 2026-12-20

### Added

- Added support for 26.4.1

## [3.0.0] - 2026-12-20

### Added

- Added support for Minecraft 26.2 and 26.4. ([#647](https://github.com/IMB11-Mods/JavaEditionMods/pull/647))
- Added NeoForge support. ([#647](https://github.com/IMB11-Mods/JavaEditionMods/pull/647))
- Added support for [REI](https://modrinth.com/mod/rei) and [JEI](https://modrinth.com/mod/jei). The REI and JEI overlays use a fixed fade in animation matching the background fade speed. ([#647](https://github.com/IMB11-Mods/JavaEditionMods/pull/647))
- Added support for [Polytone](https://modrinth.com/mod/polytone) GUI modifier sprites. ([#647](https://github.com/IMB11-Mods/JavaEditionMods/pull/647))
- Added `InventoryAnimationsAPI.excludeScreen` which lets other mods opt their screens out of the animations. ([#647](https://github.com/IMB11-Mods/JavaEditionMods/pull/647))

### Changed

- Flow is now Inventory Animations. The mod id is now `inventory_animations`. ([#647](https://github.com/IMB11-Mods/JavaEditionMods/pull/647))
- `FlowAPI` renamed to `InventoryAnimationsAPI`. ([#647](https://github.com/IMB11-Mods/JavaEditionMods/pull/647))

### Removed

- Removed background blur options. Minecraft's own Menu Background Blurriness setting now controls the blur amount. ([#647](https://github.com/IMB11-Mods/JavaEditionMods/pull/647))

### Fixed

- Fixed issue where backgrounds drawn by other mods, such as [Blur+](https://modrinth.com/mod/blur-plus) and [Inventory Blur](https://modrinth.com/mod/inventory-blur), sliding with the screen. ([#647](https://github.com/IMB11-Mods/JavaEditionMods/pull/647))
- Fixed issue with [Inventory Blur](https://modrinth.com/mod/inventory-blur)'s background being fully replaced by Flow's tint. ([#647](https://github.com/IMB11-Mods/JavaEditionMods/pull/647))
- Fixed issue where opening a [Colossal Chests](https://modrinth.com/mod/colossal-chests) chest crashed the game. ([#647](https://github.com/IMB11-Mods/JavaEditionMods/pull/647))
- Fixed issue where [Storage Drawers](https://modrinth.com/mod/storagedrawers) screens were invisible. ([#647](https://github.com/IMB11-Mods/JavaEditionMods/pull/647))
- Fixed issue where [Blur+](https://modrinth.com/mod/blur-plus) opened the inventory twice. ([#647](https://github.com/IMB11-Mods/JavaEditionMods/pull/647))
- Fixed issue where [TrashSlot](https://modrinth.com/mod/trashslot)'s trash slot was invisible. ([#647](https://github.com/IMB11-Mods/JavaEditionMods/pull/647))
- Fixed issue where [Stylish Effects](https://modrinth.com/mod/stylish-effects)' effect widgets did not show until the inventory was closed. ([#647](https://github.com/IMB11-Mods/JavaEditionMods/pull/647))
- Fixed issue where [WTHIT](https://modrinth.com/mod/wthit)'s durability bars appeared behind items rendered in the inventory. ([#647](https://github.com/IMB11-Mods/JavaEditionMods/pull/647))
- Fixed issue where everything inside container screens could turn invisible. ([#647](https://github.com/IMB11-Mods/JavaEditionMods/pull/647))
- Fixed inventories briefly showing without textures at the start of the animation. ([#647](https://github.com/IMB11-Mods/JavaEditionMods/pull/647))

## [2.2.0]

### Changed

- Moved to the [JavaEditionMods](https://github.com/IMB11-Mods/JavaEditionMods) monorepo.
