package com.skyframework.miningenchants.datagen;

import com.skyframework.miningenchants.MinersEnchantsMod;
import com.skyframework.miningenchants.ModTags;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public final class ModBlockTagsProvider extends BlockTagsProvider {
    /** Every vanilla 1.21.1 {@code #minecraft:*_ores} block tag. */
    private static final List<TagKey<Block>> VANILLA_ORE_TAGS = List.of(
            BlockTags.COAL_ORES, BlockTags.COPPER_ORES, BlockTags.IRON_ORES, BlockTags.GOLD_ORES,
            BlockTags.REDSTONE_ORES, BlockTags.LAPIS_ORES, BlockTags.DIAMOND_ORES, BlockTags.EMERALD_ORES);

    public ModBlockTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                                ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, MinersEnchantsMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        addOres(ModTags.Blocks.VEIN_MINER_TARGETS);
        addOres(ModTags.Blocks.SMELTING_TOUCH_TARGETS);
    }

    private void addOres(TagKey<Block> tag) {
        var appender = tag(tag).addOptionalTag(Tags.Blocks.ORES); // c:ores: vanilla and modded ores
        VANILLA_ORE_TAGS.forEach(appender::addTag);
    }
}
