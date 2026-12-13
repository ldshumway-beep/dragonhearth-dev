package dev.dragonhearth.tweaks;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Client only, loaded only with Petrichor. When lightning strikes, Petrichor brightens the sky by drawing
 * an additive box (four sides and a top, open at the bottom) 50 blocks around the camera during the
 * AFTER_SKY stage. Without shaders it blends into the sky; with a shader pack (Bliss) it shows up as a
 * glowing cube around the player. While shaders are on, this zeroes the flash for that one stage only,
 * so Petrichor skips the box; its flash on the world, the bolts and the thunder are untouched.
 */
final class LightningSkyBoxFix {
    private static Object lightning;
    private static Field flash;
    private static Field previousFlash;
    private static Method irisApi;
    private static boolean broken;

    private static boolean active;
    private static float savedFlash;
    private static float savedPreviousFlash;

    private LightningSkyBoxFix() {}

    static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, LightningSkyBoxFix::before);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, LightningSkyBoxFix::after);
    }

    private static void before(RenderLevelStageEvent event) {
        if (broken || event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY
                || !FtbSidebarCentering.HIDE_SKY_FLASH_BOX.get() || !shadersOn()) {
            return;
        }
        try {
            if (lightning == null) {
                Class<?> weather = Class.forName("com.pockyl.petrichor.client.WeatherClient");
                Field f = weather.getDeclaredField("LIGHTNING");
                f.setAccessible(true);
                lightning = f.get(null);
                flash = lightning.getClass().getDeclaredField("flash");
                previousFlash = lightning.getClass().getDeclaredField("previousFlash");
                flash.setAccessible(true);
                previousFlash.setAccessible(true);
            }
            savedFlash = flash.getFloat(lightning);
            savedPreviousFlash = previousFlash.getFloat(lightning);
            if (savedFlash != 0.0F || savedPreviousFlash != 0.0F) {
                flash.setFloat(lightning, 0.0F);
                previousFlash.setFloat(lightning, 0.0F);
                active = true;
            }
        } catch (Throwable t) {
            broken = true;
            System.err.println("[Dragonhearth Tweaks] lightning sky-box fix disabled: " + t);
        }
    }

    private static void after(RenderLevelStageEvent event) {
        if (!active || event.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY) {
            return;
        }
        active = false;
        try {
            flash.setFloat(lightning, savedFlash);
            previousFlash.setFloat(lightning, savedPreviousFlash);
        } catch (Throwable t) {
            broken = true;
        }
    }

    private static boolean shadersOn() {
        try {
            if (irisApi == null) {
                irisApi = Class.forName("net.irisshaders.iris.api.v0.IrisApi").getMethod("getInstance");
            }
            Object api = irisApi.invoke(null);
            return (Boolean) api.getClass().getMethod("isShaderPackInUse").invoke(api);
        } catch (ClassNotFoundException e) {
            return false;
        } catch (Throwable t) {
            return false;
        }
    }
}
