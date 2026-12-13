package dev.dragonhearth.tweaks;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.client.sounds.SoundManager;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Petrichor's rain is a few looping sounds placed around the player; each tick they move only 15%
 * of the way to where they should be, so while you walk the rain trails about a block behind you.
 * After Petrichor's own step we move them a further share of the remaining distance (client config
 * [petrichor] rainFollow; 0 = Petrichor's own behaviour). Client only, and only with Petrichor.
 */
final class RainSoundCatchup {
    private RainSoundCatchup() {}

    private static final String LOOP_SOUND = "com.pockyl.petrichor.client.sound.LoopSound";

    private static Field engineF, tickingF, xF, yF, zF, txF, tyF, tzF;
    private static boolean failed;

    static void register() {
        NeoForge.EVENT_BUS.addListener(RainSoundCatchup::onTick);
    }

    private static void onTick(ClientTickEvent.Post event) {
        if (failed) {
            return;
        }
        double k;
        try {
            k = FtbSidebarCentering.RAIN_FOLLOW.get();
        } catch (RuntimeException ex) {
            return;
        }
        if (k <= 0.0) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused()) {
            return;
        }
        try {
            List<?> ticking = tickingSounds(mc.getSoundManager());
            if (ticking == null || ticking.isEmpty()) {
                return;
            }
            for (Object o : new ArrayList<>(ticking)) {
                if (o == null || !LOOP_SOUND.equals(o.getClass().getName())) {
                    continue;
                }
                if (txF == null) {
                    Class<?> c = o.getClass();
                    txF = open(c.getDeclaredField("targetX"));
                    tyF = open(c.getDeclaredField("targetY"));
                    tzF = open(c.getDeclaredField("targetZ"));
                }
                follow(o, xF, txF, k);
                follow(o, yF, tyF, k);
                follow(o, zF, tzF, k);
            }
        } catch (ReflectiveOperationException | RuntimeException ex) {
            failed = true;
            System.err.println("[dragonhearth_tweaks] rain sound catch-up turned off: " + ex);
        }
    }

    private static void follow(Object o, Field pos, Field target, double k) throws IllegalAccessException {
        double p = pos.getDouble(o);
        double t = target.getDouble(o);
        pos.setDouble(o, p + (t - p) * k);
    }

    private static List<?> tickingSounds(SoundManager manager) throws ReflectiveOperationException {
        if (engineF == null) {
            for (Field f : SoundManager.class.getDeclaredFields()) {
                if (f.getType() == SoundEngine.class) {
                    engineF = open(f);
                    break;
                }
            }
            tickingF = open(SoundEngine.class.getDeclaredField("tickingSounds"));
            xF = open(AbstractSoundInstance.class.getDeclaredField("x"));
            yF = open(AbstractSoundInstance.class.getDeclaredField("y"));
            zF = open(AbstractSoundInstance.class.getDeclaredField("z"));
        }
        Object engine = engineF.get(manager);
        return engine == null ? null : (List<?>) tickingF.get(engine);
    }

    private static Field open(Field f) {
        f.setAccessible(true);
        return f;
    }
}
