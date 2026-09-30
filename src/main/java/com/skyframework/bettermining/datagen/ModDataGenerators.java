package com.skyframework.bettermining.datagen;

import com.skyframework.bettermining.BetterMiningMod;
import com.skyframework.bettermining.enchantment.ModEnchantments;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.DatapackBuiltinEntriesProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

public final class ModDataGenerators {
    private static final RegistrySetBuilder DATAPACK_ENTRIES = new RegistrySetBuilder()
            .add(Registries.ENCHANTMENT, ModEnchantments::bootstrap);

    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper existingFiles = event.getExistingFileHelper();
        CompletableFuture<HolderLookup.Provider> lookup = event.getLookupProvider();

        // data/bettermining_sf/enchantment/*.json
        DatapackBuiltinEntriesProvider datapackEntries = generator.addProvider(event.includeServer(),
                new DatapackBuiltinEntriesProvider(output, lookup, DATAPACK_ENTRIES, Set.of(BetterMiningMod.MOD_ID)));
        // Lookup that also contains our enchantments, for providers that reference them.
        CompletableFuture<HolderLookup.Provider> lookupWithEntries = datapackEntries.getRegistryProvider();

        ModBlockTagsProvider blockTags = generator.addProvider(event.includeServer(),
                new ModBlockTagsProvider(output, lookup, existingFiles));
        generator.addProvider(event.includeServer(),
                new ModItemTagsProvider(output, lookup, blockTags.contentsGetter(), existingFiles));
        generator.addProvider(event.includeServer(),
                new ModEnchantmentTagsProvider(output, lookupWithEntries, existingFiles));
        generator.addProvider(event.includeServer(),
                new ModLootModifierProvider(output, lookupWithEntries));
    }

    private ModDataGenerators() {
    }
}
