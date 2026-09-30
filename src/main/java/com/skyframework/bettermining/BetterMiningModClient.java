package com.skyframework.bettermining;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

// Never loaded on dedicated servers.
@Mod(value = BetterMiningMod.MOD_ID, dist = Dist.CLIENT)
public final class BetterMiningModClient {
    public BetterMiningModClient(ModContainer container) {
        // Mods screen > BetterMining > Config.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
