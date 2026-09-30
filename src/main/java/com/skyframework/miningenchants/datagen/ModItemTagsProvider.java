package com.skyframework.miningenchants.datagen;

import com.skyframework.miningenchants.MinersEnchantsMod;
import com.skyframework.miningenchants.ModTags;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public final class ModItemTagsProvider extends ItemTagsProvider {
    public ModItemTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                               CompletableFuture<TagsProvider.TagLookup<Block>> blockTags,
                               ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, blockTags, MinersEnchantsMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        // Vein Miner: pickaxes only by default.
        tag(ModTags.Items.VEIN_MINER_ENCHANTABLE).addTag(ItemTags.PICKAXES);
        // Smelting Touch: the same items as Fortune and Silk Touch (axes, pickaxes, shovels, hoes).
        tag(ModTags.Items.SMELTING_TOUCH_ENCHANTABLE).addTag(ItemTags.MINING_LOOT_ENCHANTABLE);
    }
}
