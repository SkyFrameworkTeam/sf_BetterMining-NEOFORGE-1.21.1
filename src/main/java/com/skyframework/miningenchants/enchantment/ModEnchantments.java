package com.skyframework.miningenchants.enchantment;

import com.skyframework.miningenchants.MinersEnchantsMod;
import com.skyframework.miningenchants.ModTags;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;

/**
 * Data-driven enchantments: {@link #bootstrap} writes data/miningenchants_sf/enchantment/*.json during
 * {@code runData}. They carry no effect components; their behaviour lives in
 * {@link com.skyframework.miningenchants.enchantment.veinminer.VeinMiner} and
 * {@link com.skyframework.miningenchants.enchantment.smeltingtouch.SmeltingTouchModifier}.
 *
 * <p>Costs and weights follow vanilla Fortune (rare: weight 2, anvil cost 4, min 15 + 9/level, max 65 + 9/level).
 */
public final class ModEnchantments {
    public static final ResourceKey<Enchantment> VEIN_MINER = key("vein_miner");
    public static final ResourceKey<Enchantment> SMELTING_TOUCH = key("smelting_touch");

    public static void bootstrap(BootstrapContext<Enchantment> context) {
        HolderGetter<Item> items = context.lookup(Registries.ITEM);
        HolderGetter<Enchantment> enchantments = context.lookup(Registries.ENCHANTMENT);

        context.register(VEIN_MINER, Enchantment.enchantment(
                        Enchantment.definition(
                                items.getOrThrow(ModTags.Items.VEIN_MINER_ENCHANTABLE),
                                2,
                                3,
                                Enchantment.dynamicCost(15, 9),
                                Enchantment.dynamicCost(65, 9),
                                4,
                                EquipmentSlotGroup.MAINHAND))
                .build(VEIN_MINER.location()));

        context.register(SMELTING_TOUCH, Enchantment.enchantment(
                        Enchantment.definition(
                                items.getOrThrow(ModTags.Items.SMELTING_TOUCH_ENCHANTABLE),
                                2,
                                1,
                                Enchantment.constantCost(15),
                                Enchantment.constantCost(65),
                                4,
                                EquipmentSlotGroup.MAINHAND))
                .exclusiveWith(enchantments.getOrThrow(ModTags.Enchantments.SMELTING_TOUCH_EXCLUSIVE))
                .build(SMELTING_TOUCH.location()));
    }

    /** Level of the enchantment on the stack, honouring NeoForge's enchantment-level hooks. 0 if absent. */
    public static int getLevel(Level level, ResourceKey<Enchantment> key, ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        return level.registryAccess()
                .registryOrThrow(Registries.ENCHANTMENT)
                .getHolder(key)
                .map(holder -> stack.getEnchantmentLevel((Holder<Enchantment>) holder))
                .orElse(0);
    }

    private static ResourceKey<Enchantment> key(String path) {
        return ResourceKey.create(Registries.ENCHANTMENT, MinersEnchantsMod.id(path));
    }

    private ModEnchantments() {
    }
}
