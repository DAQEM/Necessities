# Changelog

All notable changes to Necessities are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [23.1.0] - 2026-12-13

### Added
- Added in-game tests for permission fallback levels (regular player, operator, console) and for home name tab completion in chat.

### Changed
- Ported Necessities and `testmod` from Minecraft 26.3 to Minecraft 26.4 across Fabric and NeoForge (Fabric API `0.169.4+26.4`, Fabric Loader `0.20.1`, NeoForge `26.4.0.26-beta`, NeoForm `26.4-1`).
- Updated upstream DAQEM library dependencies to Knot `23.2.12`, UILib `23.1.0`, and YAMLConfig `23.1.0`.
- Migrated all command requirements from lambdas to Knot's `requirePermission`, as Minecraft 26.4 refuses to start with lambda requirements.
- Commands run by the console or a command block on behalf of a player (e.g. `/execute as`) are now checked against the permission level of that source instead of the player's permission nodes.
- Migrated command suggestions from the removed `SharedSuggestionProvider` to `SuggestionProviders.serverOnly` and `SuggestionContext`, and string arguments from `StringArgumentType` to `StringArgument`.
- Migrated `ChatFormatter#flattenToLiteral` from `Component#visit` to `FormattedText#visitWithoutResult`.
- Updated Mixins for Minecraft 26.4:
  - `ServerLevelMixin` updated to the new `Level` constructor without the debug flag and biome zoom seed.
  - `CommandSourceStackMixin` no longer implements the removed `SharedSuggestionProvider`.
- Updated GitHub Actions branch triggers (`publish.yml` → `26.4`, `test.yml` → `26.4-dev`) and `settings.gradle` project name (`Necessities 26.4`).

### Fixed
- Permission nodes of commands (e.g. `necessities.command.fly`) can now be granted and denied by permission managers on NeoForge. Before, only the operator level counted there.

## [22.1.0] - 2026-12-13

### Changed
- Ported Necessities and `testmod` from Minecraft 26.2 to Minecraft 26.3 across Fabric and NeoForge (Fabric API `0.169.0+26.3`, Fabric Loader `0.20.1`, NeoForge `26.3.0.119`, NeoForm `26.3-1`, Fabric Loom `1.20.2`, ModDevGradle `2.0.150`, Gradle `9.9.4`).
- Updated upstream DAQEM library dependencies to Knot `22.2.11`, UILib `22.1.1`, and YAMLConfig `22.1.1`.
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
