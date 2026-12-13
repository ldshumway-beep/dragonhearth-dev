package dev.dragonhearth.tweaks;

import net.neoforged.fml.ModContainer;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

/** Turns on NeoForge's built-in settings screen: Mods -> Dragonhearth Tweaks -> Config. Client only. */
final class ConfigScreenSetup {
    private ConfigScreenSetup() {}

    static void register(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }
}
