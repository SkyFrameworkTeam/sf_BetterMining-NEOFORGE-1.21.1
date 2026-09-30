package com.skyframework.miningenchants;

import com.mojang.logging.LogUtils;
import com.skyframework.miningenchants.datagen.ModDataGenerators;
import com.skyframework.miningenchants.enchantment.smeltingtouch.SmeltingTouchModifier;
import com.skyframework.miningenchants.enchantment.veinminer.VeinMiner;
import com.mojang.serialization.MapCodec;
import java.util.function.Supplier;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.slf4j.Logger;

@Mod(MinersEnchantsMod.MOD_ID)
public final class MinersEnchantsMod {
    public static final String MOD_ID = "miningenchants_sf";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static final DeferredRegister<MapCodec<? extends IGlobalLootModifier>> LOOT_MODIFIERS =
            DeferredRegister.create(NeoForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, MOD_ID);
    public static final Supplier<MapCodec<SmeltingTouchModifier>> SMELTING_TOUCH_MODIFIER =
            LOOT_MODIFIERS.register("smelting_touch", () -> SmeltingTouchModifier.CODEC);

    public MinersEnchantsMod(IEventBus modBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, MinersConfig.SPEC);

        LOOT_MODIFIERS.register(modBus);
        modBus.addListener(ModDataGenerators::gatherData);
        NeoForge.EVENT_BUS.register(VeinMiner.class);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
