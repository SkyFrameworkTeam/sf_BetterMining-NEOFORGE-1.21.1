package com.skyframework.miningenchants;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// Never loaded on dedicated servers.
@Mod(value = MinersEnchantsMod.MOD_ID, dist = Dist.CLIENT)
public final class MinersEnchantsModClient {
    public MinersEnchantsModClient(ModContainer container) {
        // Mods screen > Miner's Enchants > Config.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
