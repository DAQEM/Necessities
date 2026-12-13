# Changelog

All notable changes to Necessities are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [22.1.0] - 2026-12-13

### Changed
- Ported Necessities and `testmod` from Minecraft 26.2 to Minecraft 26.3 across Fabric and NeoForge (Fabric API `0.169.0+26.3`, Fabric Loader `0.20.1`, NeoForge `26.3.0.119`, NeoForm `26.3-1`, Fabric Loom `1.20.2`, ModDevGradle `2.0.150`, Gradle `9.9.4`).
- Updated upstream DAQEM library dependencies to Knot `22.2.10`, UILib `22.1.1`, and YAMLConfig `22.1.1`.
- Migrated overflow item dropping in `KitCommand#giveKit` from the removed `Player#drop(ItemStack, boolean)` method to `ServerPlayer#drop(ItemStack, boolean, Prediction)` with `Prediction.SERVER_ONLY`.
- Updated `necessities-common.mixins.json` `compatibilityLevel` to `JAVA_25`.
- Updated GitHub Actions branch triggers (`publish.yml` → `26.3`, `test.yml` → `26.3-dev`) and `settings.gradle` project name (`Necessities 26.3`).

### Fixed
- Fixed `/invsee` (`InvseeCommand`) crashing with a container size mismatch by wrapping `target.getInventory()` in `InvseeContainer` (54 slots) instead of passing the 41-slot player inventory directly to `ChestMenu.sixRows`.

## [21.1.0] - 2026-07-30

### Changed
- Ported Necessities from Minecraft 26.1.2 to Minecraft 26.2 (Fabric API `0.156.0+26.2`, Fabric Loader `0.19.3`, NeoForge `26.2.0.37-beta`, NeoForm `26.2-2`, Knot `21.2.0`, UILib `21.1.1`, YAMLConfig `21.1.0`).

## [20.1.0] - 2026-07-05

### Changed
- Ported Necessities from Minecraft 1.21.11 to Minecraft 26.1.2 and Java 25.
- Updated GitHub Actions workflows for JDK 25 and `26.1.2` / `26.1.2-dev` branches.

### Fixed
- Removed unused import from `NecessitiesNeoForge`.

## [19.1.0] - 2026-02-19

### Changed
- Improved multi-loader Gradle setup and publishing configuration.

### Fixed
- Fixed Fabric permissions package handling.
- Fixed `sourcesJar` `archiveClassifier` naming.

## [19.0.1] - 2025-12-21

### Added
- Added `/heal`, `/feed`, `/vanish`, `/fly`, `/invsee`, `/enderchest`, `/rtp`, and `/kit` commands.
- Added command enable/alias configuration (`CommandConfig`) and additional mod config options (`NecessitiesConfig`).
- Added permission checks and permission-based home count and nickname length limits.

### Changed
- Ported Necessities from Minecraft 1.21.9 to Minecraft 1.21.11.

### Fixed
- Fixed `/delwarp` command not working.

## [19.0.0] - 2025-10-03

### Changed
- Ported Necessities from Minecraft 1.21.6 to Minecraft 1.21.9.

## [1.0.0-1.21.6] - 2025-09-08

### Changed
- Ported Necessities from Minecraft 1.21.5 to Minecraft 1.21.6.

## [0.1.2-1.21] - 2025-01-24

### Added
- Initial Necessities implementation with weather, time, spawn, warp, home, back, TPA, nickname, AFK, reply, broadcast, and gamemode commands.
- Added server-side translation flattening when Necessities is not installed on the connecting client.

### Fixed
- Fixed cross-dimension teleportation, component flattening, already-AFK handling, NeoForge/Forge compatibility, and player/world data saving.
