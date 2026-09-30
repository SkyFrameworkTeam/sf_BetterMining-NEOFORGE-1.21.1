package com.skyframework.bettermining;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class BetterMiningConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue VEIN_MINER_ENABLED;
    public static final ModConfigSpec.BooleanValue VEIN_MINER_REQUIRE_SNEAKING;
    public static final ModConfigSpec.IntValue VEIN_MINER_EXTRA_BLOCKS_1;
    public static final ModConfigSpec.IntValue VEIN_MINER_EXTRA_BLOCKS_2;
    public static final ModConfigSpec.IntValue VEIN_MINER_EXTRA_BLOCKS_3;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> VEIN_MINER_ALLOWED_BLOCKS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> VEIN_MINER_BLOCKED_BLOCKS;

    public static final ModConfigSpec.BooleanValue SMELTING_TOUCH_ENABLED;

    static {
        BUILDER.push("vein_miner");
        VEIN_MINER_ENABLED = BUILDER
                .comment("If false, Vein Miner does nothing (the enchantment still exists and can still be obtained).")
                .translation("bettermining_sf.configuration.vein_miner_enabled")
                .define("enabled", true);
        VEIN_MINER_REQUIRE_SNEAKING = BUILDER
                .comment("If true, Vein Miner only triggers while the player is sneaking.")
                .translation("bettermining_sf.configuration.require_sneaking")
                .define("require_sneaking", true);
        VEIN_MINER_EXTRA_BLOCKS_1 = extraBlocks(1, 3);
        VEIN_MINER_EXTRA_BLOCKS_2 = extraBlocks(2, 6);
        VEIN_MINER_EXTRA_BLOCKS_3 = extraBlocks(3, 12);
        VEIN_MINER_ALLOWED_BLOCKS = BUILDER
                .comment("Extra blocks Vein Miner may break, besides the block tag #bettermining_sf:vein_miner_targets",
                        "(which holds #c:ores and the vanilla #minecraft:*_ores tags).",
                        "Entries are block ids (\"minecraft:obsidian\") or block tags (\"#minecraft:logs\").")
                .translation("bettermining_sf.configuration.allowed_blocks")
                .defineListAllowEmpty("allowed_blocks", List.of(), () -> "", BetterMiningConfig::isBlockOrTagId);
        VEIN_MINER_BLOCKED_BLOCKS = BUILDER
                .comment("Blocks Vein Miner must never break, even if they are ores. Same format as allowed_blocks.",
                        "The blocked list wins over the allowed list and the tag.")
                .translation("bettermining_sf.configuration.blocked_blocks")
                .defineListAllowEmpty("blocked_blocks", List.of(), () -> "", BetterMiningConfig::isBlockOrTagId);
        BUILDER.pop();

        BUILDER.push("smelting_touch");
        SMELTING_TOUCH_ENABLED = BUILDER
                .comment("If false, Smelting Touch does nothing (the enchantment still exists and can still be obtained).")
                .translation("bettermining_sf.configuration.smelting_touch_enabled")
                .define("enabled", true);
        BUILDER.pop();
    }

    public static final ModConfigSpec SPEC = BUILDER.build();

    /** Extra blocks Vein Miner may break, NOT counting the block the player mined. */
    public static int veinMinerExtraBlocks(int level) {
        return switch (Math.min(level, 3)) {
            case 1 -> VEIN_MINER_EXTRA_BLOCKS_1.get();
            case 2 -> VEIN_MINER_EXTRA_BLOCKS_2.get();
            default -> VEIN_MINER_EXTRA_BLOCKS_3.get();
        };
    }

    // Key named extra_blocks_* (not max_blocks_*): it used to count the mined block too, and a new key makes
    // existing config files pick up the new defaults instead of silently keeping the old totals.
    private static ModConfigSpec.IntValue extraBlocks(int level, int defaultValue) {
        return BUILDER
                .comment("Vein Miner " + level + ": extra connected blocks broken, NOT counting the one you mined.")
                .translation("bettermining_sf.configuration.extra_blocks_level_" + level)
                .defineInRange("extra_blocks_level_" + level, defaultValue, 0, 1024);
    }

    private static boolean isBlockOrTagId(Object value) {
        return value instanceof String s && ResourceLocation.tryParse(s.startsWith("#") ? s.substring(1) : s) != null;
    }

    private BetterMiningConfig() {
    }
}
