# BetterMining

A NeoForge mod for **Minecraft 1.21.1** by **SkyFramework** that adds mining enchantments.

> Screenshots: _coming soon_.

## Status

**Version 1.0.0: automated tests pass, manual testing not yet done.**

- ✅ 20 automated in-game tests (`./gradlew runGameTestServer`), with a simulated player mining in survival.
  They cover the exact number of blocks per Vein Miner level (on a 14-ore copper vein), sneaking, veins
  smaller than the limit, separate veins, the correct tool, diagonal veins, Fortune and Silk
  Touch, a nearly broken tool, a protection mod cancelling a break, and Smelting Touch on iron, gold, copper
  and diamond (no furnace recipe), including with Vein Miner and Fortune.
- ✅ The dev server and client start without errors (the server also with Open Parties and Claims).
- ⏳ **Pending, to be done by the author:** manual testing in game, in multiplayer, and with a real claims mod.
  See [TESTING.md](TESTING.md).

## Enchantments

### Vein Miner (I–III)

Sneak while mining an ore and you also mine the same ore connected to it, including diagonally.

- Breaks up to **3 / 6 / 12 extra** blocks at levels I / II / III, **not counting the one you mined**
  (configurable). Example: on a vein of 14 copper ores, level I breaks the ore you mine plus 3 connected ones.
- Only while **sneaking** by default (`require_sneaking`); without sneaking, only the mined block breaks.
- Only ores: `#c:ores` and every vanilla `#minecraft:*_ores` tag (tag `bettermining_sf:vein_miner_targets`,
  plus the allowed/blocked lists in the config).
- Only when your tool can harvest that ore (no vein with a wooden pickaxe on iron).
- Pickaxes only by default (item tag `bettermining_sf:enchantable/vein_miner`).
- Each block costs durability (Unbreaking applies). It stops before your tool would break: the tool is left with at least 1 durability.
- Fortune, Silk Touch and Smelting Touch apply to every block.
- Respects claims and protections: every extra block fires its own `BlockEvent.BreakEvent`, and a cancelled
  block is skipped.

### Smelting Touch (I)

Ores drop their furnace result: raw iron becomes iron ingots, raw copper becomes copper ingots, and so on.

- Uses the game's real smelting recipes, including recipes from mods and datapacks. Drops with no smelting
  recipe (diamonds, coal, emeralds...) are unchanged.
- Fortune applies first, then the drops are smelted (Fortune III on iron ore → up to 4 ingots).
- Works with Vein Miner.
- Cannot be combined with Silk Touch.
- Applies to ores (block tag `bettermining_sf:smelting_touch_targets`). Goes on axes, pickaxes, shovels and hoes, like Fortune.
- It does not give furnace experience.

## How to get them

Both enchantments are obtained like Efficiency or Fortune, except that mobs never spawn with them:

| Source | Details |
| --- | --- |
| Enchanting table | Yes (`#minecraft:in_enchanting_table`) |
| Chest loot | Yes, on randomly enchanted books and tools (`#minecraft:on_random_loot`) |
| Fishing | Yes, from the treasure category (vanilla's fishing treasure uses `#minecraft:on_random_loot`) |
| Villagers | Yes, librarian books (`#minecraft:tradeable`). With the *Villager Trade Rebalance* experiment: Vein Miner from desert librarians, Smelting Touch from taiga librarians. |
| Anvil | Combine a book with a tool |

Weights and costs follow vanilla Fortune (rare).

## Configuration

`config/bettermining_sf-common.toml`, also editable in game from *Mods → BetterMining → Config*.

| Option | Default | Description |
| --- | --- | --- |
| `vein_miner.enabled` | `true` | Turn Vein Miner's effect on/off |
| `vein_miner.require_sneaking` | `true` | Only trigger while sneaking |
| `vein_miner.extra_blocks_level_1/2/3` | `3` / `6` / `12` | Extra connected blocks per break, not counting the mined one |
| `vein_miner.allowed_blocks` | `[]` | Extra blocks or `#tags` Vein Miner may break |
| `vein_miner.blocked_blocks` | `[]` | Blocks or `#tags` it must never break (wins over everything) |
| `smelting_touch.enabled` | `true` | Turn Smelting Touch's effect on/off |

Turning an enchantment off disables its effect. The enchantment itself still exists, because 1.21 enchantments are
data. To stop it from appearing, remove it from the tags above with a datapack.

## Building

Requires JDK 21.

```sh
./gradlew build              # jar in build/libs/
./gradlew runData            # regenerates src/generated/resources
./gradlew runClient          # dev client
./gradlew runServer          # dev server
./gradlew runGameTestServer  # automated in-game tests
```

Add `-Pinclude_opac=true` to launch the dev runs with Open Parties and Claims, to test claims by hand. It is never
added to the published jar.

## Planned

- An area (3x3) mining enchantment. The code is organised for it: one class per enchantment, with block breaking
  shared in `util/BlockBreaker`.

## License

MIT. See [LICENSE](LICENSE).

## Links

- Issues and suggestions: https://github.com/SkyFrameworkTeam/SkyFrameworkMods-Issues/issues
- Discord: TODO(Javi): add the SkyFramework Discord invite.
- How this mod was made (AI assistance): [AI_DISCLOSURE.md](AI_DISCLOSURE.md)
- Design notes: [DESIGN.md](DESIGN.md)
