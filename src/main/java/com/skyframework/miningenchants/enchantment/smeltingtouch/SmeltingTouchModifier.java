package com.skyframework.miningenchants.enchantment.smeltingtouch;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.skyframework.miningenchants.MinersConfig;
import com.skyframework.miningenchants.MinersEnchantsMod;
import com.skyframework.miningenchants.ModTags;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifier;

/**
 * Smelting Touch as a Global Loot Modifier (data/miningenchants_sf/loot_modifiers/smelting_touch.json).
 *
 * <p>Why a GLM and not {@code BlockDropsEvent} (both exist in NeoForge 21.1): GLMs run inside
 * {@code LootTable#getRandomItems}, after the table's own functions, so Fortune's {@code apply_bonus} has already
 * multiplied the drops when we smelt them. They also apply to any roll of a block loot table made with a tool, and
 * the "which tool" check lives in data (a {@code match_tool} condition), not code. Vein Miner's extra blocks
 * roll the same loot table with the same tool, so they are smelted too.
 *
 * <p>The JSON conditions require Smelting Touch and no Silk Touch on the tool; this class additionally requires
 * the broken block to be in {@code #miningenchants_sf:smelting_touch_targets} (ores).
 */
public final class SmeltingTouchModifier extends LootModifier {
    public static final MapCodec<SmeltingTouchModifier> CODEC =
            RecordCodecBuilder.mapCodec(instance -> codecStart(instance).apply(instance, SmeltingTouchModifier::new));

    public SmeltingTouchModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> generatedLoot, LootContext context) {
        if (!MinersConfig.SMELTING_TOUCH_ENABLED.get()) {
            return generatedLoot;
        }
        BlockState state = context.getParamOrNull(LootContextParams.BLOCK_STATE);
        if (state == null || !state.is(ModTags.Blocks.SMELTING_TOUCH_TARGETS)) {
            return generatedLoot;
        }
        ServerLevel level = context.getLevel();
        ObjectArrayList<ItemStack> smelted = new ObjectArrayList<>(generatedLoot.size());
        for (ItemStack stack : generatedLoot) {
            addSmelted(level, stack, smelted);
        }
        return smelted;
    }

    /** Adds the furnace result of {@code stack} (same amount), or {@code stack} itself if nothing smelts it. */
    private static void addSmelted(ServerLevel level, ItemStack stack, ObjectArrayList<ItemStack> out) {
        SingleRecipeInput input = new SingleRecipeInput(stack);
        ItemStack result = level.getRecipeManager()
                .getRecipeFor(RecipeType.SMELTING, input, level)
                .map(recipe -> recipe.value().assemble(input, level.registryAccess()))
                .orElse(ItemStack.EMPTY);
        if (result.isEmpty()) {
            out.add(stack);
            return;
        }
        int total = result.getCount() * stack.getCount();
        while (total > 0) {
            int count = Math.min(total, result.getMaxStackSize());
            out.add(result.copyWithCount(count));
            total -= count;
        }
    }

    @Override
    public MapCodec<? extends IGlobalLootModifier> codec() {
        return MinersEnchantsMod.SMELTING_TOUCH_MODIFIER.get();
    }
}
