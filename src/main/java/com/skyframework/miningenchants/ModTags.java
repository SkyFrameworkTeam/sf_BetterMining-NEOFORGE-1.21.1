package com.skyframework.miningenchants;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;

/** All tags can be extended from a datapack with {@code "replace": false}. */
public final class ModTags {
    public static final class Blocks {
        /** Blocks Vein Miner may break (ores). Further tuned by the allowed/blocked lists in the config. */
        public static final TagKey<Block> VEIN_MINER_TARGETS = TagKey.create(Registries.BLOCK, MinersEnchantsMod.id("vein_miner_targets"));
        /** Blocks whose drops Smelting Touch smelts (ores). */
        public static final TagKey<Block> SMELTING_TOUCH_TARGETS = TagKey.create(Registries.BLOCK, MinersEnchantsMod.id("smelting_touch_targets"));

        private Blocks() {
        }
    }

    public static final class Items {
        public static final TagKey<Item> VEIN_MINER_ENCHANTABLE = TagKey.create(Registries.ITEM, MinersEnchantsMod.id("enchantable/vein_miner"));
        public static final TagKey<Item> SMELTING_TOUCH_ENCHANTABLE = TagKey.create(Registries.ITEM, MinersEnchantsMod.id("enchantable/smelting_touch"));

        private Items() {
        }
    }

    public static final class Enchantments {
        public static final TagKey<Enchantment> SMELTING_TOUCH_EXCLUSIVE = TagKey.create(Registries.ENCHANTMENT, MinersEnchantsMod.id("exclusive_set/smelting_touch"));

        private Enchantments() {
        }
    }

    private ModTags() {
    }
}
