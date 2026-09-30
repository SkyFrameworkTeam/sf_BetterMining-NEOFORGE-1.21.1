package com.skyframework.miningenchants.datagen;

import com.skyframework.miningenchants.MinersEnchantsMod;
import com.skyframework.miningenchants.ModTags;
import com.skyframework.miningenchants.enchantment.ModEnchantments;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EnchantmentTagsProvider;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.item.enchantment.Enchantments;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * How the enchantments are obtained. In vanilla 1.21.1, Efficiency and Fortune are only in
 * {@code #minecraft:non_treasure}, which feeds {@code in_enchanting_table}, {@code on_random_loot} (chests AND
 * treasure fishing: {@code gameplay/fishing/treasure} uses {@code enchant_with_levels} with
 * {@code options: #minecraft:on_random_loot}) and {@code tradeable} (librarian books). But {@code non_treasure}
 * also feeds {@code on_mob_spawn_equipment} and {@code on_traded_equipment}, so zombies could spawn holding
 * Smelting Touch shovels. We therefore add ourselves to those three tags directly and skip {@code non_treasure}.
 *
 * <p>For the experimental Villager Trade Rebalance (tags {@code trades/<biome>_common|special}), vanilla puts
 * Efficiency in desert_special and Fortune in taiga_special; we use the matching {@code _common} tags.
 */
public final class ModEnchantmentTagsProvider extends EnchantmentTagsProvider {
    public ModEnchantmentTagsProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider,
                                      ExistingFileHelper existingFileHelper) {
        super(output, lookupProvider, MinersEnchantsMod.MOD_ID, existingFileHelper);
    }

    @Override
    protected void addTags(HolderLookup.Provider provider) {
        tag(ModTags.Enchantments.SMELTING_TOUCH_EXCLUSIVE).add(Enchantments.SILK_TOUCH);

        tag(EnchantmentTags.IN_ENCHANTING_TABLE).add(ModEnchantments.VEIN_MINER, ModEnchantments.SMELTING_TOUCH);
        tag(EnchantmentTags.ON_RANDOM_LOOT).add(ModEnchantments.VEIN_MINER, ModEnchantments.SMELTING_TOUCH);
        tag(EnchantmentTags.TRADEABLE).add(ModEnchantments.VEIN_MINER, ModEnchantments.SMELTING_TOUCH);
        tag(EnchantmentTags.TRADES_DESERT_COMMON).add(ModEnchantments.VEIN_MINER);
        tag(EnchantmentTags.TRADES_TAIGA_COMMON).add(ModEnchantments.SMELTING_TOUCH);
    }
}
