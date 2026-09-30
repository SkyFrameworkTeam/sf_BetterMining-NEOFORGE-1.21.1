package com.skyframework.bettermining.enchantment.veinminer;

import com.skyframework.bettermining.BetterMiningConfig;
import com.skyframework.bettermining.ModTags;
import com.skyframework.bettermining.enchantment.ModEnchantments;
import com.skyframework.bettermining.util.BlockBreaker;
import com.skyframework.bettermining.util.BlockMatcher;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * Vein Miner: breaking an ore while sneaking also breaks the same block connected to it (faces, edges and
 * corners, i.e. the 26 neighbours), up to a per-level number of EXTRA blocks (the mined block is not counted).
 *
 * <p>Listens at LOWEST priority and never for cancelled events, so if a protection mod cancels the original
 * break nothing happens. Each extra block is broken through {@link BlockBreaker}, which fires its own
 * BreakEvent (and ignores it here thanks to its per-player recursion guard).
 */
public final class VeinMiner {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!BetterMiningConfig.VEIN_MINER_ENABLED.get() || BlockBreaker.isBreaking(player)) {
            return;
        }
        // The game mode, not Player#isCreative: creative breaks drop nothing and cost no durability.
        if (player.gameMode.isCreative() || player.isSpectator()) {
            return;
        }
        if (BetterMiningConfig.VEIN_MINER_REQUIRE_SNEAKING.get() && !player.isShiftKeyDown()) {
            return;
        }
        ItemStack tool = player.getMainHandItem();
        int enchantLevel = ModEnchantments.getLevel(level, ModEnchantments.VEIN_MINER, tool);
        if (enchantLevel <= 0) {
            return;
        }
        BlockPos origin = event.getPos();
        BlockState state = event.getState();
        if (!isVeinBlock(state) || !state.canHarvestBlock(level, origin, player)) {
            return; // only ores, and only with the correct tool for them
        }

        int extraBlocks = BetterMiningConfig.veinMinerExtraBlocks(enchantLevel);
        if (extraBlocks > 0) {
            BlockBreaker.breakBlocks(player, tool, findVein(level, origin, state.getBlock(), extraBlocks));
        }
    }

    public static boolean isVeinBlock(BlockState state) {
        if (BlockMatcher.matchesAny(state, BetterMiningConfig.VEIN_MINER_BLOCKED_BLOCKS.get())) {
            return false;
        }
        return state.is(ModTags.Blocks.VEIN_MINER_TARGETS) || BlockMatcher.matchesAny(state, BetterMiningConfig.VEIN_MINER_ALLOWED_BLOCKS.get());
    }

    /** Breadth-first search, so the closest blocks are broken first. Does not include {@code origin}. */
    static List<BlockPos> findVein(ServerLevel level, BlockPos origin, Block block, int max) {
        List<BlockPos> vein = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        seen.add(origin);
        queue.add(origin);

        while (!queue.isEmpty() && vein.size() < max) {
            BlockPos current = queue.poll();
            for (BlockPos next : BlockPos.betweenClosed(current.offset(-1, -1, -1), current.offset(1, 1, 1))) {
                if (vein.size() >= max) {
                    break;
                }
                BlockPos pos = next.immutable();
                if (!seen.add(pos) || !level.isLoaded(pos)) {
                    continue;
                }
                if (level.getBlockState(pos).is(block)) {
                    vein.add(pos);
                    queue.add(pos);
                }
            }
        }
        return vein;
    }

    private VeinMiner() {
    }
}
