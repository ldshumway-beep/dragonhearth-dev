package dev.dragonhearth.tweaks;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.GraphicsStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.network.chat.Component;
import net.minecraft.client.ParticleStatus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * In-game quality preset (Mods -> Dragonhearth Tweaks -> Config -> Performance).
 * STEAM_DECK turns down video settings, turns shaders off and lowers Distant Horizons; the
 * player's own settings are saved first and put back when they switch back to NORMAL.
 * Distant Horizons is changed through its API as a temporary override, so DH's own config file
 * is never touched; the override is re-applied each time the game starts while the preset is on.
 */
final class PerformancePreset {
    private PerformancePreset() {}

    public enum Mode { NORMAL, STEAM_DECK }

    private static Mode applied;
    private static boolean dhPending;
    private static boolean dh;

    static void register() {
        dh = ModList.get().isLoaded("distanthorizons");
        NeoForge.EVENT_BUS.addListener(PerformancePreset::onTick);
    }

    private static Path backupFile() {
        return FMLPaths.CONFIGDIR.get().resolve("dragonhearth_tweaks-preset-backup.properties");
    }

    private static void onTick(ClientTickEvent.Post event) {
        Mode want;
        try {
            want = FtbSidebarCentering.PRESET.get();
        } catch (RuntimeException ex) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (applied == null) {
            // Game start: video and shader settings are already saved in their own files.
            applied = want;
            dhPending = want == Mode.STEAM_DECK;
        } else if (want != applied) {
            try {
                if (want == Mode.STEAM_DECK) {
                    backup(mc.options);
                    applyDeck(mc.options);
                    say(mc, "Steam Deck preset on: lower video settings, shaders off, shorter Distant Horizons range.");
                } else {
                    restore(mc.options);
                    say(mc, "Steam Deck preset off: your previous settings are back.");
                }
            } catch (RuntimeException | IOException ex) {
                System.err.println("[dragonhearth_tweaks] could not change quality preset: " + ex);
            }
            applied = want;
            dhPending = true;
        }
        if (dhPending && dh) {
            try {
                if (DhPreset.apply(applied == Mode.STEAM_DECK)) {
                    dhPending = false;
                }
            } catch (RuntimeException | LinkageError ex) {
                dhPending = false;
                System.err.println("[dragonhearth_tweaks] could not change Distant Horizons settings: " + ex);
            }
        } else {
            dhPending = false;
        }
    }

    private static void applyDeck(Options o) {
        o.renderDistance().set(8);
        o.graphicsMode().set(GraphicsStatus.FAST);
        o.particles().set(ParticleStatus.DECREASED);
        o.entityShadows().set(false);
        o.cloudStatus().set(CloudStatus.OFF);
        o.biomeBlendRadius().set(1);
        o.framerateLimit().set(60);
        o.entityDistanceScaling().set(0.75);
        o.save();
        setShaders(false);
    }

    private static void backup(Options o) throws IOException {
        Properties p = new Properties();
        p.setProperty("renderDistance", String.valueOf(o.renderDistance().get()));
        p.setProperty("graphicsMode", o.graphicsMode().get().name());
        p.setProperty("particles", o.particles().get().name());
        p.setProperty("entityShadows", String.valueOf(o.entityShadows().get()));
        p.setProperty("cloudStatus", o.cloudStatus().get().name());
        p.setProperty("biomeBlendRadius", String.valueOf(o.biomeBlendRadius().get()));
        p.setProperty("framerateLimit", String.valueOf(o.framerateLimit().get()));
        p.setProperty("entityDistanceScaling", String.valueOf(o.entityDistanceScaling().get()));
        Boolean shaders = shadersOn();
        if (shaders != null) {
            p.setProperty("shaders", String.valueOf(shaders));
        }
        try (Writer w = Files.newBufferedWriter(backupFile())) {
            p.store(w, "Settings from before the Steam Deck preset was turned on");
        }
    }

    private static void restore(Options o) throws IOException {
        Path f = backupFile();
        if (!Files.exists(f)) {
            return;
        }
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(f)) {
            p.load(r);
        }
        o.renderDistance().set(Integer.parseInt(p.getProperty("renderDistance", "12")));
        o.graphicsMode().set(GraphicsStatus.valueOf(p.getProperty("graphicsMode", "FANCY")));
        o.particles().set(ParticleStatus.valueOf(p.getProperty("particles", "ALL")));
        o.entityShadows().set(Boolean.parseBoolean(p.getProperty("entityShadows", "true")));
        o.cloudStatus().set(CloudStatus.valueOf(p.getProperty("cloudStatus", "FANCY")));
        o.biomeBlendRadius().set(Integer.parseInt(p.getProperty("biomeBlendRadius", "2")));
        o.framerateLimit().set(Integer.parseInt(p.getProperty("framerateLimit", "120")));
        o.entityDistanceScaling().set(Double.parseDouble(p.getProperty("entityDistanceScaling", "1.0")));
        o.save();
        if (p.containsKey("shaders")) {
            setShaders(Boolean.parseBoolean(p.getProperty("shaders")));
        }
        Files.deleteIfExists(f);
    }

    /** Iris through its public API, by reflection so the mod still loads without Iris. */
    private static Object irisConfig() {
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            Object inst = api.getMethod("getInstance").invoke(null);
            return api.getMethod("getConfig").invoke(inst);
        } catch (ReflectiveOperationException | LinkageError ex) {
            return null;
        }
    }

    private static Boolean shadersOn() {
        Object c = irisConfig();
        if (c == null) {
            return null;
        }
        try {
            return (Boolean) c.getClass().getMethod("areShadersEnabled").invoke(c);
        } catch (ReflectiveOperationException ex) {
            return null;
        }
    }

    private static void setShaders(boolean on) {
        Object c = irisConfig();
        if (c == null) {
            return;
        }
        try {
            c.getClass().getMethod("setShadersEnabledAndApply", boolean.class).invoke(c, on);
        } catch (ReflectiveOperationException ex) {
            System.err.println("[dragonhearth_tweaks] could not switch shaders: " + ex);
        }
    }

    private static void say(Minecraft mc, String text) {
        if (mc.player != null) {
            mc.player.displayClientMessage(Component.literal(text), false);
        }
    }
}
