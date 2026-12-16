# Changelog

All notable changes to Necessities are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [2.0.0-PR1] - 2026-12-16

Backport of Necessities 9.1.0-PR2 (Minecraft 1.21.1) to Minecraft 1.20.1 on Fabric and Forge. The commands, permission nodes, configs and fixes of 9.1.0-PR2 are kept, except for the differences below.

### Changed
- Backported Necessities and `testmod` to Minecraft 1.20.1 and Java 17 (Fabric API `0.92.13+1.20.1`, Fabric Loader `0.20.1`, Forge `47.4.29`, Parchment `2023.09.03`). Forge replaces NeoForge, so `necessities-neoforge` is now `necessities-forge`.
- Updated the DAQEM dependencies to their 1.20.1 snapshots: Knot `2.0.0-PR1`, UILib `2.0.0-PR1` and YAMLConfig `2.0.0-PR1`.
- The build uses `fabric-loom` `1.10.5`, ModDevGradle (`net.neoforged.moddev.legacyforge`) `2.0.150` and Gradle `8.14.9`. `necessities-fabric` is published with intermediary names and `necessities-forge` with SRG names, both with `necessities.refmap.json`. `necessities-common` keeps its Mojang names.
- CI: `publish.yml` runs on `1.20.1`, `publish-snapshot.yml` on `1.20.1-snapshot` and `test.yml` on both.
- The mc-test scenarios only run on Fabric, as mc-test can't launch Forge.

### Differences from 9.1.0-PR2
- Minecraft 1.20.1 has no item components. Kit items have an `nbt` field instead of `components`, either as a JSON object or as a string with NBT as used in commands. A kit that still has `components` is not loaded, and an error in the log says why:
  ```json
  {
    "id": "minecraft:diamond_sword",
    "nbt": {"Enchantments": [{"id": "minecraft:sharpness", "lvl": 5}]}
  }
  ```

### API differences from 9.1.0-PR2
- Removed `KitManager#setRegistries`. Enchantments are not in a datapack registry in this version, so kits need no registries to load.

## [9.1.0-PR2] - 2026-12-15

### Changed
- Updated Knot to `9.2.0-PR2` and YAMLConfig to `9.1.0-PR3`.
- The test kits are now loaded by both `testmod-fabric` and `testmod-neoforge`, and include a kit with enchantments. The NeoForge test runs now use `necessities_test` instead of `jobsplus_test`.

### Fixed
- `/afk` failed with "Unknown or incomplete command".
- The AFK status of a player ended when anyone sent a chat message or used `/say`. Now only messages from the player themself end it.
- Clients with Necessities installed were never detected and always received messages in the language of the server. They now receive translatable messages, other clients still receive plain text.
- `/spawn` teleported to 0, 0, 0 in a new world until the world was saved for the first time. It now uses the world spawn right away.
- Kits with components that need registries, such as enchantments, failed to load.
- Removed the missing `icon.png` from `fabric.mod.json`.
- Removed an unreachable case from `/sethome` without a name. Its behavior is unchanged.

## [9.1.0-PR1] - 2026-12-15

Backport of Necessities 23.1.0 (Minecraft 26.4) to Minecraft 1.21.1. The commands, permission nodes, configs, kits and saved data of 26.4 are kept, except for the differences below.

### Changed
- Backported Necessities and `testmod` to Minecraft 1.21.1 and Java 21 (Fabric API `0.116.19+1.21.1`, Fabric Loader `0.20.1`, NeoForge `21.1.268`, NeoForm `1.21.1-20240808.144430`, Parchment `2024.11.17`).
- Updated upstream DAQEM library dependencies to the 1.21.1 snapshots Knot `9.2.0-PR1`, UILib `9.1.0-PR2` and YAMLConfig `9.1.0-PR2`.
- The build uses `net.fabricmc.fabric-loom-remap` `1.17.21`, ModDevGradle `2.0.150` and Gradle `9.9.4`. `necessities-fabric` is published with intermediary names and `necessities.refmap.json`, `necessities-common` and `necessities-neoforge` use Mojang names.
- CI: `publish.yml` runs on `1.21.1`, `test.yml` on `1.21.1-dev`, and the new `publish-snapshot.yml` publishes `-PR` versions from `1.21.1-snapshot` to the DAQEM Maven snapshots.

### Differences from 23.1.0
- Minecraft 1.21.1 only has a world spawn in the overworld. `/setspawn` in another dimension still sets the spawn of `/spawn`, but does not move the world spawn.
- Minecraft 1.21.1 has one time for all dimensions. `/day`, `/noon`, `/night` and `/midnight` set it from every dimension.
- `/sun`, `/rain` and `/thunder` also set the thunder time, like the `/weather` command.

### API differences from 23.1.0
- `Identifier` is `ResourceLocation`.
- `Kit#items()` returns a list of `ItemStack` instead of `ItemStackTemplate`. The JSON format of kits is unchanged.
- `Position#fromRespawnData` takes a `LevelData` instead of `LevelData.RespawnData`.
- Removed `NecessitiesServerPlayer#necessities$getNewRespawnData`, as `LevelData.RespawnData` does not exist.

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
