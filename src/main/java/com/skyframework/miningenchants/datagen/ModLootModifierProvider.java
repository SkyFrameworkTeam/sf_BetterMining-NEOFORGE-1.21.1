package com.skyframework.miningenchants.datagen;

import com.skyframework.miningenchants.MinersEnchantsMod;
import com.skyframework.miningenchants.enchantment.ModEnchantments;
import com.skyframework.miningenchants.enchantment.smeltingtouch.SmeltingTouchModifier;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.advancements.critereon.EnchantmentPredicate;
import net.minecraft.advancements.critereon.ItemEnchantmentsPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.ItemSubPredicates;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;
import net.neoforged.neoforge.common.data.GlobalLootModifierProvider;

public final class ModLootModifierProvider extends GlobalLootModifierProvider {
    public ModLootModifierProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries, MinersEnchantsMod.MOD_ID);
    }

    @Override
    protected void start() {
        add("smelting_touch", new SmeltingTouchModifier(new LootItemCondition[] {
                toolHas(ModEnchantments.SMELTING_TOUCH).build(),
                // Belt and braces: the two are exclusive, but a /enchant'ed or modded tool could carry both,
                // and smelting a Silk Touch ore block would turn it into an ingot.
                toolHas(Enchantments.SILK_TOUCH).invert().build()
        }));
    }

    /** Same predicate vanilla uses for {@code BlockLootSubProvider#hasSilkTouch}. */
    private LootItemCondition.Builder toolHas(ResourceKey<Enchantment> enchantment) {
        HolderLookup.RegistryLookup<Enchantment> enchantments = registries.lookupOrThrow(Registries.ENCHANTMENT);
        return MatchTool.toolMatches(ItemPredicate.Builder.item().withSubPredicate(
                ItemSubPredicates.ENCHANTMENTS,
                ItemEnchantmentsPredicate.enchantments(
                        List.of(new EnchantmentPredicate(enchantments.getOrThrow(enchantment), MinMaxBounds.Ints.atLeast(1))))));
    }
}
