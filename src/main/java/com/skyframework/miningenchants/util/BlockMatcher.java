package com.skyframework.miningenchants.util;

import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.state.BlockState;

/** Matches a block against config entries that are block ids ("minecraft:obsidian") or tags ("#minecraft:logs"). */
public final class BlockMatcher {
    public static boolean matchesAny(BlockState state, List<? extends String> entries) {
        for (String entry : entries) {
            if (matches(state, entry)) {
                return true;
            }
        }
        return false;
    }

    private static boolean matches(BlockState state, String entry) {
        if (entry.startsWith("#")) {
            ResourceLocation tagId = ResourceLocation.tryParse(entry.substring(1));
            return tagId != null && state.is(TagKey.create(Registries.BLOCK, tagId));
        }
        ResourceLocation blockId = ResourceLocation.tryParse(entry);
        return blockId != null && BuiltInRegistries.BLOCK.getKey(state.getBlock()).equals(blockId);
    }

    private BlockMatcher() {
    }
}
