# Design — BetterMining

This file only contains what is recorded in the code and in my project notes. Sections marked TODO are for me to write.

## Why this mod exists (the problem it solves on my server)

Same design as [sf_BetterMining-FABRIC-1.21.1](https://github.com/SkyFrameworkTeam/sf_BetterMining-FABRIC-1.21.1).

My survival worlds lacked help for mining, but the other mining mods felt very impersonal and too easy to use, so I decided to turn it into a customizable system of mining enchantments.

## Key design decisions

I decided everything. Claude only wrote and reviewed the code following my instructions to carry out the whole process. Everything has been reviewed and supervised by me, in every mod I create.

Technical details recorded in the project notes:

- Enchantments: Vein Miner (I-III) and Smelting Touch.
- Smelting Touch is a Global Loot Modifier (not a block-drops event) so Fortune is applied before smelting.
- Vein Miner breaks each block with `ServerPlayerGameMode#destroyBlock` (util/BlockBreaker), so every block fires the normal break event (claims/protection mods can cancel it). It always leaves at least 1 durability.
- The block limit includes the block you mined.
- Renamed on 2026-09-30 from "Miner's Enchants" (never published, so no migration was needed).
- Fabric: the enchantments were not added to any obtain tag (table, loot, villagers); fixed by adding the `data/minecraft/tags/enchantment/*` JSON files by hand (2026-10-27).

## Problems found while using it

The problems I found using this mod in particular were the number of veins it mines and the activation method.

## Permissions

No commands.

## Naming and versioning

- Naming: every SkyFramework mod starts with `sf_` (project folder, mod id and jar name). Rule set on 2026-10-28.
  This mod keeps its older id `bettermining_sf`: changing the id of a released mod breaks existing worlds (items and registries).
- Versioning: `mod_version` in `gradle.properties` (the loader is part of the version, e.g. `1.0.0-NEOFORGE`).
- Jar names follow `sf_<id>-<loader>-<minecraft>-<version>.jar` in the newer mods.

## More detailed notes

- [TESTING.md](TESTING.md)
- [README.md](README.md)
