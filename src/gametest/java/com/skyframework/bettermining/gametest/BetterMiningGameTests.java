package com.skyframework.bettermining.gametest;

import com.skyframework.bettermining.BetterMiningConfig;
import com.skyframework.bettermining.BetterMiningMod;
import com.skyframework.bettermining.enchantment.ModEnchantments;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

/**
 * Automated checks run by {@code ./gradlew runGameTestServer}. A mock player in survival mines with
 * {@code ServerPlayerGameMode#destroyBlock}, the same call a real left-click ends in, so BreakEvent, tool damage,
 * loot tables, Fortune/Silk Touch and the Smelting Touch loot modifier all run for real.
 */
@GameTestHolder(BetterMiningMod.MOD_ID)
@PrefixGameTestTemplate(false)
@SuppressWarnings("removal") // makeMockServerPlayerInLevel is the only mock-player helper in 1.21.1
public final class BetterMiningGameTests {
    private static final String EMPTY = "empty9"; // 9x9x9, relative coords 0..8
    private static final BlockPos ORIGIN = new BlockPos(0, 2, 0);

    // --- enchantment data ---------------------------------------------------------------------------

    @GameTest(template = EMPTY)
    public static void enchantmentDefinitions(GameTestHelper helper) {
        Registry<Enchantment> registry = helper.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT);
        Holder<Enchantment> vein = registry.getHolderOrThrow(ModEnchantments.VEIN_MINER);
        Holder<Enchantment> smelting = registry.getHolderOrThrow(ModEnchantments.SMELTING_TOUCH);
        Holder<Enchantment> silk = registry.getHolderOrThrow(Enchantments.SILK_TOUCH);
        Holder<Enchantment> fortune = registry.getHolderOrThrow(Enchantments.FORTUNE);

        helper.assertTrue(vein.value().getMaxLevel() == 3, "Vein Miner max level should be 3");
        helper.assertTrue(smelting.value().getMaxLevel() == 1, "Smelting Touch max level should be 1");
        helper.assertFalse(Enchantment.areCompatible(smelting, silk), "Smelting Touch must be exclusive with Silk Touch");
        helper.assertTrue(Enchantment.areCompatible(smelting, fortune), "Smelting Touch must combine with Fortune");
        helper.assertTrue(Enchantment.areCompatible(vein, fortune) && Enchantment.areCompatible(vein, silk), "Vein Miner combines with both");

        for (Holder<Enchantment> e : List.of(vein, smelting)) {
            helper.assertTrue(e.is(EnchantmentTags.IN_ENCHANTING_TABLE), e.getRegisteredName() + " missing from #in_enchanting_table");
            helper.assertTrue(e.is(EnchantmentTags.ON_RANDOM_LOOT), e.getRegisteredName() + " missing from #on_random_loot");
            helper.assertTrue(e.is(EnchantmentTags.TRADEABLE), e.getRegisteredName() + " missing from #tradeable");
            helper.assertFalse(e.is(EnchantmentTags.TREASURE), e.getRegisteredName() + " must not be treasure");
            helper.assertFalse(e.is(EnchantmentTags.ON_MOB_SPAWN_EQUIPMENT), e.getRegisteredName() + " must not be on mob equipment");
        }
        helper.assertTrue(vein.value().isSupportedItem(new ItemStack(Items.IRON_PICKAXE)), "Vein Miner on pickaxes");
        helper.assertFalse(vein.value().isSupportedItem(new ItemStack(Items.IRON_SHOVEL)), "Vein Miner is pickaxe-only");
        helper.assertTrue(smelting.value().isSupportedItem(new ItemStack(Items.IRON_PICKAXE)), "Smelting Touch on pickaxes");
        helper.succeed();
    }

    // --- Vein Miner ----------------------------------------------------------------------------------
    // Expected numbers come from the requirement (3 / 6 / 12 EXTRA blocks, the mined block not counted), not
    // from the code. Every Vein Miner test pins the config to its defaults, so an edited run/config file
    // cannot make them pass or fail.

    @GameTest(template = EMPTY)
    public static void veinMinerDefaultsAre3_6_12ExtraBlocks(GameTestHelper helper) {
        helper.assertTrue(BetterMiningConfig.VEIN_MINER_EXTRA_BLOCKS_1.getDefault() == 3, "level I default must be 3 extra blocks");
        helper.assertTrue(BetterMiningConfig.VEIN_MINER_EXTRA_BLOCKS_2.getDefault() == 6, "level II default must be 6 extra blocks");
        helper.assertTrue(BetterMiningConfig.VEIN_MINER_EXTRA_BLOCKS_3.getDefault() == 12, "level III default must be 12 extra blocks");
        helper.assertTrue(BetterMiningConfig.VEIN_MINER_REQUIRE_SNEAKING.getDefault(), "sneaking is required by default");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void veinMinerLevel1OnCopperVeinOf14Breaks1Plus3(GameTestHelper helper) {
        assertCopperVeinOf14(helper, 1, 3);
    }

    @GameTest(template = EMPTY)
    public static void veinMinerLevel2OnCopperVeinOf14Breaks1Plus6(GameTestHelper helper) {
        assertCopperVeinOf14(helper, 2, 6);
    }

    @GameTest(template = EMPTY)
    public static void veinMinerLevel3OnCopperVeinOf14Breaks1Plus12(GameTestHelper helper) {
        assertCopperVeinOf14(helper, 3, 12);
    }

    /** The reported case: a connected vein of 14 copper ores, iron pickaxe, sneaking. */
    private static void assertCopperVeinOf14(GameTestHelper helper, int level, int extra) {
        withDefaultVeinConfig(() -> {
            placeOres(helper, Blocks.COPPER_ORE, 14);
            ServerPlayer player = miner(helper, tool(helper, Items.IRON_PICKAXE, ModEnchantments.VEIN_MINER, level), true);
            mine(helper, player, ORIGIN);

            int broken = 14 - count(helper, Blocks.COPPER_ORE);
            helper.assertTrue(broken == 1 + extra,
                    "level " + level + " on a vein of 14: expected the mined ore + " + extra + " = " + (1 + extra) + ", got " + broken);
            int damage = player.getMainHandItem().getDamageValue();
            helper.assertTrue(damage == 1 + extra, "each broken block costs 1 durability: expected " + (1 + extra) + ", got " + damage);
        });
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void veinMinerWithoutSneakingBreaksOnlyTheMinedBlock(GameTestHelper helper) {
        withDefaultVeinConfig(() -> {
            for (int level = 1; level <= 3; level++) {
                clearArea(helper);
                placeOres(helper, Blocks.COPPER_ORE, 14);
                mine(helper, miner(helper, tool(helper, Items.IRON_PICKAXE, ModEnchantments.VEIN_MINER, level), false), ORIGIN);
                int broken = 14 - count(helper, Blocks.COPPER_ORE);
                helper.assertTrue(broken == 1, "level " + level + " without sneaking: expected 1, got " + broken);
            }
        });
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void veinMinerVeinSmallerThanLimitBreaksWholeVein(GameTestHelper helper) {
        withDefaultVeinConfig(() -> {
            placeOres(helper, Blocks.COPPER_ORE, 5); // 1 + 4 extra; level III allows 12
            mine(helper, miner(helper, tool(helper, Items.IRON_PICKAXE, ModEnchantments.VEIN_MINER, 3), true), ORIGIN);
            helper.assertTrue(count(helper, Blocks.COPPER_ORE) == 0, "the whole vein of 5 should break");
        });
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void veinMinerDiagonalOnlyVein(GameTestHelper helper) {
        // Six copper ores touching only by their corners: (0,1,0), (1,2,1) ... (5,6,5).
        BlockPos start = new BlockPos(0, 1, 0);
        withDefaultVeinConfig(() -> {
            placeDiagonal(helper, 6);
            mine(helper, miner(helper, tool(helper, Items.IRON_PICKAXE, ModEnchantments.VEIN_MINER, 1), true), start);
            for (int i = 1; i <= 3; i++) {
                helper.assertBlockPresent(Blocks.AIR, start.offset(i, i, i)); // the 3 nearest along the diagonal
            }
            helper.assertBlockPresent(Blocks.COPPER_ORE, start.offset(4, 4, 4));
            helper.assertBlockPresent(Blocks.COPPER_ORE, start.offset(5, 5, 5));

            clearArea(helper);
            placeDiagonal(helper, 6);
            mine(helper, miner(helper, tool(helper, Items.IRON_PICKAXE, ModEnchantments.VEIN_MINER, 3), true), start);
            helper.assertTrue(count(helper, Blocks.COPPER_ORE) == 0, "level III should follow the whole diagonal vein of 6");
        });
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void veinMinerLeavesSeparatedVeinIntact(GameTestHelper helper) {
        withDefaultVeinConfig(() -> {
            for (int x = 0; x < 5; x++) {
                helper.setBlock(ORIGIN.offset(x, 0, 0), Blocks.COPPER_ORE); // vein A (mined)
                helper.setBlock(ORIGIN.offset(x, 0, 2), Blocks.COPPER_ORE); // vein B, one air block away: not connected
            }
            mine(helper, miner(helper, tool(helper, Items.IRON_PICKAXE, ModEnchantments.VEIN_MINER, 3), true), ORIGIN);
            for (int x = 0; x < 5; x++) {
                helper.assertBlockPresent(Blocks.AIR, ORIGIN.offset(x, 0, 0));
                helper.assertBlockPresent(Blocks.COPPER_ORE, ORIGIN.offset(x, 0, 2));
            }
        });
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void veinMinerNeedsCorrectTool(GameTestHelper helper) {
        withDefaultVeinConfig(() -> {
            placeOres(helper, Blocks.IRON_ORE, 12);
            ServerPlayer player = miner(helper, tool(helper, Items.WOODEN_PICKAXE, ModEnchantments.VEIN_MINER, 3), true);
            mine(helper, player, ORIGIN);
            helper.assertTrue(count(helper, Blocks.IRON_ORE) == 11, "a wooden pickaxe cannot harvest iron: no vein");
            helper.assertTrue(dropped(helper, Items.RAW_IRON) == 0, "no drops with the wrong tool");
        });
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void veinMinerFollowsDiagonalsOfSameBlockOnly(GameTestHelper helper) {
        withDefaultVeinConfig(() -> {
            helper.setBlock(ORIGIN, Blocks.IRON_ORE);
            helper.setBlock(ORIGIN.offset(1, 1, 1), Blocks.IRON_ORE);   // corner-connected
            helper.setBlock(ORIGIN.offset(2, 2, 1), Blocks.IRON_ORE);   // edge-connected to the previous one
            helper.setBlock(ORIGIN.offset(0, 0, 1), Blocks.COAL_ORE);   // touching, but a different ore
            helper.setBlock(ORIGIN.offset(6, 0, 6), Blocks.IRON_ORE);   // not connected
            mine(helper, miner(helper, tool(helper, Items.DIAMOND_PICKAXE, ModEnchantments.VEIN_MINER, 3), true), ORIGIN);

            helper.assertBlockPresent(Blocks.AIR, ORIGIN.offset(1, 1, 1));
            helper.assertBlockPresent(Blocks.AIR, ORIGIN.offset(2, 2, 1));
            helper.assertBlockPresent(Blocks.COAL_ORE, ORIGIN.offset(0, 0, 1));
            helper.assertBlockPresent(Blocks.IRON_ORE, ORIGIN.offset(6, 0, 6));
        });
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void veinMinerWithFortune(GameTestHelper helper) {
        withDefaultVeinConfig(() -> {
            placeOres(helper, Blocks.COAL_ORE, 20);
            ItemStack pick = tool(helper, Items.DIAMOND_PICKAXE, ModEnchantments.VEIN_MINER, 3);
            enchant(helper, pick, Enchantments.FORTUNE, 3);
            mine(helper, miner(helper, pick, true), ORIGIN);

            helper.assertTrue(count(helper, Blocks.COAL_ORE) == 7, "1 + 12 of 20 should break");
            // Without Fortune, 13 ores drop exactly 13 coal. Fortune III gives 1-4 each, so P(exactly 13) = 0.4^13.
            int coal = dropped(helper, Items.COAL);
            helper.assertTrue(coal > 13, "Fortune must apply to every vein block, got " + coal + " coal");
        });
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void veinMinerWithSilkTouch(GameTestHelper helper) {
        withDefaultVeinConfig(() -> {
            placeOres(helper, Blocks.IRON_ORE, 12);
            ItemStack pick = tool(helper, Items.DIAMOND_PICKAXE, ModEnchantments.VEIN_MINER, 1);
            enchant(helper, pick, Enchantments.SILK_TOUCH, 1);
            mine(helper, miner(helper, pick, true), ORIGIN);

            helper.assertTrue(dropped(helper, Items.IRON_ORE) == 4, "Silk Touch: 1 + 3 ore blocks, got " + dropped(helper, Items.IRON_ORE));
            helper.assertTrue(dropped(helper, Items.RAW_IRON) == 0, "Silk Touch: no raw iron");
        });
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void veinMinerStopsBeforeToolBreaks(GameTestHelper helper) {
        withDefaultVeinConfig(() -> {
            placeOres(helper, Blocks.IRON_ORE, 12);
            ItemStack pick = tool(helper, Items.IRON_PICKAXE, ModEnchantments.VEIN_MINER, 3);
            pick.setDamageValue(pick.getMaxDamage() - 4); // 4 uses left; level III would allow 12 extra
            ServerPlayer player = miner(helper, pick, true);
            mine(helper, player, ORIGIN);

            // 2 extra blocks (4 → 2 left), then the mined block itself (→ 1 left). It must never break.
            ItemStack after = player.getMainHandItem();
            helper.assertTrue(after.is(Items.IRON_PICKAXE), "the pickaxe broke");
            helper.assertTrue(after.getMaxDamage() - after.getDamageValue() == 1, "expected 1 use left, got " + (after.getMaxDamage() - after.getDamageValue()));
            helper.assertTrue(count(helper, Blocks.IRON_ORE) == 9, "expected 3 broken, got " + (12 - count(helper, Blocks.IRON_ORE)));
        });
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void veinMinerRespectsCancelledBreakEvents(GameTestHelper helper) {
        placeOres(helper, Blocks.IRON_ORE, 9); // rows of 5 + 4, all connected
        BlockPos protectedPos = ORIGIN.offset(1, 0, 1);
        BlockPos protectedAbs = helper.absolutePos(protectedPos);
        // Simulates a claim/protection mod that forbids breaking one block.
        Consumer<BlockEvent.BreakEvent> protection = event -> {
            if (event.getPos().equals(protectedAbs)) {
                event.setCanceled(true);
            }
        };
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, false, BlockEvent.BreakEvent.class, protection);
        try {
            withDefaultVeinConfig(() ->
                    mine(helper, miner(helper, tool(helper, Items.DIAMOND_PICKAXE, ModEnchantments.VEIN_MINER, 3), true), ORIGIN));
        } finally {
            NeoForge.EVENT_BUS.unregister(protection);
        }
        helper.assertBlockPresent(Blocks.IRON_ORE, protectedPos);
        helper.assertTrue(count(helper, Blocks.IRON_ORE) == 1, "the other 8 should break");
        helper.succeed();
    }

    // --- Smelting Touch ------------------------------------------------------------------------------

    @GameTest(template = EMPTY)
    public static void smeltingTouchIron(GameTestHelper helper) {
        assertSmelts(helper, Blocks.IRON_ORE, Items.RAW_IRON, Items.IRON_INGOT, 1, 1);
    }

    @GameTest(template = EMPTY)
    public static void smeltingTouchGold(GameTestHelper helper) {
        assertSmelts(helper, Blocks.DEEPSLATE_GOLD_ORE, Items.RAW_GOLD, Items.GOLD_INGOT, 1, 1);
    }

    @GameTest(template = EMPTY)
    public static void smeltingTouchCopper(GameTestHelper helper) {
        assertSmelts(helper, Blocks.COPPER_ORE, Items.RAW_COPPER, Items.COPPER_INGOT, 2, 5);
    }

    private static void assertSmelts(GameTestHelper helper, Block ore, Item raw, Item ingot, int min, int max) {
        helper.setBlock(ORIGIN, ore);
        mine(helper, miner(helper, tool(helper, Items.DIAMOND_PICKAXE, ModEnchantments.SMELTING_TOUCH, 1), false), ORIGIN);
        int ingots = dropped(helper, ingot);
        helper.assertTrue(dropped(helper, raw) == 0, "raw " + raw + " should have been smelted");
        helper.assertTrue(ingots >= min && ingots <= max, "expected " + min + "-" + max + " " + ingot + ", got " + ingots);
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void smeltingTouchLeavesUnsmeltableDrops(GameTestHelper helper) {
        helper.setBlock(ORIGIN, Blocks.DIAMOND_ORE); // diamonds have no furnace recipe
        mine(helper, miner(helper, tool(helper, Items.DIAMOND_PICKAXE, ModEnchantments.SMELTING_TOUCH, 1), false), ORIGIN);
        helper.assertTrue(dropped(helper, Items.DIAMOND) == 1, "diamond ore should still drop 1 diamond");
        helper.succeed();
    }

    @GameTest(template = EMPTY)
    public static void smeltingTouchWithVeinMinerAndFortune(GameTestHelper helper) {
        placeOres(helper, Blocks.IRON_ORE, 20);
        ItemStack pick = tool(helper, Items.DIAMOND_PICKAXE, ModEnchantments.VEIN_MINER, 3);
        enchant(helper, pick, ModEnchantments.SMELTING_TOUCH, 1);
        enchant(helper, pick, Enchantments.FORTUNE, 3);
        withDefaultVeinConfig(() -> mine(helper, miner(helper, pick, true), ORIGIN));

        int ingots = dropped(helper, Items.IRON_INGOT);
        helper.assertTrue(dropped(helper, Items.RAW_IRON) == 0, "vein blocks must be smelted too");
        helper.assertTrue(ingots > 13, "Fortune must multiply before smelting: got " + ingots + " ingots from 13 ores");
        helper.succeed();
    }

    // --- helpers -------------------------------------------------------------------------------------

    /** Runs {@code body} with the Vein Miner config at its defaults, restoring the previous values afterwards. */
    private static void withDefaultVeinConfig(Runnable body) {
        List<ModConfigSpec.IntValue> limits = List.of(BetterMiningConfig.VEIN_MINER_EXTRA_BLOCKS_1,
                BetterMiningConfig.VEIN_MINER_EXTRA_BLOCKS_2, BetterMiningConfig.VEIN_MINER_EXTRA_BLOCKS_3);
        List<Integer> oldLimits = limits.stream().map(ModConfigSpec.IntValue::get).toList();
        boolean oldEnabled = BetterMiningConfig.VEIN_MINER_ENABLED.get();
        boolean oldSneaking = BetterMiningConfig.VEIN_MINER_REQUIRE_SNEAKING.get();
        limits.forEach(limit -> limit.set(limit.getDefault()));
        BetterMiningConfig.VEIN_MINER_ENABLED.set(true);
        BetterMiningConfig.VEIN_MINER_REQUIRE_SNEAKING.set(true);
        try {
            body.run();
        } finally {
            for (int i = 0; i < limits.size(); i++) {
                limits.get(i).set(oldLimits.get(i));
            }
            BetterMiningConfig.VEIN_MINER_ENABLED.set(oldEnabled);
            BetterMiningConfig.VEIN_MINER_REQUIRE_SNEAKING.set(oldSneaking);
        }
    }

    private static void clearArea(GameTestHelper helper) {
        for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, 8, 8, 8)) {
            helper.setBlock(pos, Blocks.AIR);
        }
    }

    /** {@code amount} copper ores touching only by their corners, from (0,1,0) upwards. */
    private static void placeDiagonal(GameTestHelper helper, int amount) {
        for (int i = 0; i < amount; i++) {
            helper.setBlock(new BlockPos(i, 1 + i, i), Blocks.COPPER_ORE);
        }
    }

    /** Fills a flat, fully connected rectangle starting at {@link #ORIGIN}, 5 blocks wide along x. */
    private static void placeOres(GameTestHelper helper, Block ore, int amount) {
        for (int i = 0; i < amount; i++) {
            helper.setBlock(ORIGIN.offset(i % 5, 0, i / 5), ore);
        }
    }

    private static int count(GameTestHelper helper, Block block) {
        int count = 0;
        for (BlockPos pos : BlockPos.betweenClosed(0, 0, 0, 8, 8, 8)) {
            if (helper.getBlockState(pos).is(block)) {
                count++;
            }
        }
        return count;
    }

    private static int dropped(GameTestHelper helper, Item item) {
        return helper.getLevel().getEntitiesOfClass(ItemEntity.class, helper.getBounds().inflate(2)).stream()
                .filter(e -> e.getItem().is(item))
                .mapToInt(e -> e.getItem().getCount())
                .sum();
    }

    private static ServerPlayer miner(GameTestHelper helper, ItemStack tool, boolean sneaking) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        Vec3 pos = helper.absoluteVec(new Vec3(4.5, 6, 4.5));
        player.teleportTo(helper.getLevel(), pos.x, pos.y, pos.z, 0, 0);
        player.setItemInHand(InteractionHand.MAIN_HAND, tool);
        player.setShiftKeyDown(sneaking);
        return player;
    }

    private static void mine(GameTestHelper helper, ServerPlayer player, BlockPos relative) {
        helper.assertTrue(player.gameMode.destroyBlock(helper.absolutePos(relative)), "the mined block did not break");
        helper.getLevel().getServer().getPlayerList().remove(player);
    }

    private static ItemStack tool(GameTestHelper helper, Item item, ResourceKey<Enchantment> enchantment, int level) {
        ItemStack stack = new ItemStack(item);
        enchant(helper, stack, enchantment, level);
        return stack;
    }

    private static void enchant(GameTestHelper helper, ItemStack stack, ResourceKey<Enchantment> enchantment, int level) {
        stack.enchant(helper.getLevel().registryAccess().registryOrThrow(Registries.ENCHANTMENT).getHolderOrThrow(enchantment), level);
    }

    private BetterMiningGameTests() {
    }
}
