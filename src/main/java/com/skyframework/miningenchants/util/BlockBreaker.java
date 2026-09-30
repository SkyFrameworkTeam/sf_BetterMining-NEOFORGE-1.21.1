package com.skyframework.miningenchants.util;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * Shared "break extra blocks as if the player mined them" logic for multi-block enchantments
 * (Vein Miner now, the planned 3x3 area enchantment later).
 *
 * <p>Every block goes through {@code ServerPlayerGameMode#destroyBlock}, exactly like a normal break, so each one:
 * fires {@code BlockEvent.BreakEvent} (claim/protection mods can cancel it, and the block is then skipped),
 * checks adventure-mode and game-master restrictions, only drops items with the correct tool, costs durability
 * through {@code ItemStack#mineBlock} (Unbreaking applies), and rolls its loot table with the real tool
 * (Fortune, Silk Touch and loot modifiers such as Smelting Touch apply).
 */
public final class BlockBreaker {
    /**
     * Durability that must be left after breaking an extra block: 1 for the block the player is mining
     * (damaged after the BreakEvent that triggered us) plus 1 so the tool never breaks because of us.
     */
    private static final int RESERVED_DURABILITY = 2;

    /** Players whose extra blocks are being broken right now: their own BreakEvents must not trigger again. */
    private static final Set<UUID> BREAKING = ConcurrentHashMap.newKeySet();

    public static boolean isBreaking(ServerPlayer player) {
        return BREAKING.contains(player.getUUID());
    }

    /**
     * Breaks {@code positions} in order with {@code tool}, stopping early if the tool would break or is no longer
     * in the main hand. Returns how many blocks were actually broken.
     */
    public static int breakBlocks(ServerPlayer player, ItemStack tool, Iterable<BlockPos> positions) {
        if (!BREAKING.add(player.getUUID())) {
            return 0;
        }
        int broken = 0;
        try {
            for (BlockPos pos : positions) {
                if (player.getMainHandItem() != tool || !canAffordOneMore(tool)) {
                    break;
                }
                if (player.gameMode.destroyBlock(pos)) {
                    broken++;
                }
            }
        } finally {
            BREAKING.remove(player.getUUID());
        }
        return broken;
    }

    private static boolean canAffordOneMore(ItemStack tool) {
        if (!tool.isDamageableItem()) {
            return true;
        }
        int remaining = tool.getMaxDamage() - tool.getDamageValue();
        return remaining - 1 >= RESERVED_DURABILITY;
    }

    private BlockBreaker() {
    }
}
