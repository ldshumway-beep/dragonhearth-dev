package dev.dragonhearth.tweaks;

import java.lang.reflect.Field;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import xaero.common.HudMod;
import xaero.common.graphics.renderer.multitexture.MultiTextureRenderTypeRendererProvider;
import xaero.hud.minimap.element.render.MinimapElementReader;
import xaero.hud.minimap.element.render.MinimapElementRenderInfo;
import xaero.hud.minimap.element.render.MinimapElementRenderLocation;
import xaero.hud.minimap.element.render.MinimapElementRenderProvider;
import xaero.hud.minimap.element.render.MinimapElementRenderer;
import xaero.hud.minimap.element.render.map.MinimapElementMapRendererHandler;

/**
 * Draws the Explorer's Map texture inside Xaero's minimap, as one "element" placed at the centre
 * of the biome grid. Xaero hands us the minimap's zoom and rotation through its map handler, so the
 * layer lines up with the real map and turns with it. Off in cave mode.
 * Only loaded on the client when Xaero's Minimap is installed.
 */
final class ExplorersMapXaero {
    private ExplorersMapXaero() {}

    private static MinimapElementMapRendererHandler handler;
    private static Field zoomF, psF, pcF;
    private static int tries;
    private static boolean failed;
    private static final Object ELEMENT = new Object();

    static void ensureRegistered() {
        if (failed || tries++ % 100 != 0) {
            return;
        }
        try {
            if (HudMod.INSTANCE == null || HudMod.INSTANCE.getMinimap() == null) {
                return;
            }
            Object fbo = HudMod.INSTANCE.getMinimap().getMinimapFBORenderer();
            if (fbo == null) {
                return;
            }
            Field f = fbo.getClass().getDeclaredField("minimapElementMapRendererHandler");
            f.setAccessible(true);
            Object h = f.get(fbo);
            if (h == null || h == handler) {
                return;
            }
            Class<?> hc = MinimapElementMapRendererHandler.class;
            zoomF = hc.getDeclaredField("zoom");
            psF = hc.getDeclaredField("ps");
            pcF = hc.getDeclaredField("pc");
            zoomF.setAccessible(true);
            psF.setAccessible(true);
            pcF.setAccessible(true);
            handler = (MinimapElementMapRendererHandler) h;
            handler.add(new Layer());
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            failed = true;
            System.err.println("[dragonhearth_tweaks] Explorer's Map could not hook into Xaero's Minimap: " + ex);
        }
    }

    private static final class Layer extends MinimapElementRenderer<Object, Object> {
        Layer() {
            super(new Reader(), new Provider(), null);
        }

        @Override
        public int getOrder() {
            return -1000;
        }

        @Override
        public boolean shouldRender(MinimapElementRenderLocation location) {
            return location == MinimapElementRenderLocation.IN_MINIMAP;
        }

        @Override
        public void preRender(MinimapElementRenderInfo info, MultiBufferSource.BufferSource bs,
                              MultiTextureRenderTypeRendererProvider p) {
        }

        @Override
        public void postRender(MinimapElementRenderInfo info, MultiBufferSource.BufferSource bs,
                               MultiTextureRenderTypeRendererProvider p) {
        }

        @Override
        public boolean renderElement(Object e, boolean highlighted, boolean outOfBounds, double optionalScale,
                                     float partialTicks, double partialX, double partialY,
                                     MinimapElementRenderInfo info, GuiGraphics gg, MultiBufferSource.BufferSource bs) {
            if (info.cave || handler == null) {
                return false;
            }
            ExplorersMap.Data d = ExplorersMapClient.data();
            ResourceLocation tex = ExplorersMapClient.prepareTexture();
            if (d == null || tex == null) {
                return false;
            }
            double zoom, ps, pc;
            try {
                zoom = zoomF.getDouble(handler);
                ps = psF.getDouble(handler);
                pc = pcF.getDouble(handler);
            } catch (IllegalAccessException ex) {
                return false;
            }
            float half = d.n() * d.step() / 2.0F;
            PoseStack pose = gg.pose();
            pose.pushPose();
            pose.translate((float) partialX, (float) partialY, 0.0F);
            // Same block -> pixel transform Xaero uses for element positions (zoom + rotation).
            Matrix4f m = new Matrix4f();
            m.m00((float) (ps * zoom));
            m.m01((float) (pc * zoom));
            m.m10((float) (-pc * zoom));
            m.m11((float) (ps * zoom));
            pose.last().pose().mul(m);
            ExplorersMapClient.drawQuad(pose, bs, tex, half);
            pose.popPose();
            return true;
        }
    }

    private static final class Provider extends MinimapElementRenderProvider<Object, Object> {
        private boolean given;

        @Override
        public void begin(MinimapElementRenderLocation location, Object ctx) {
            given = !DragonhearthTweaks.EXPLORERS_MAP_ENABLED.get() || ExplorersMapClient.data() == null;
        }

        @Override
        public boolean hasNext(MinimapElementRenderLocation location, Object ctx) {
            return !given;
        }

        @Override
        public Object getNext(MinimapElementRenderLocation location, Object ctx) {
            given = true;
            return ELEMENT;
        }

        @Override
        public void end(MinimapElementRenderLocation location, Object ctx) {
        }
    }

    private static final class Reader extends MinimapElementReader<Object, Object> {
        private static double centreX() {
            ExplorersMap.Data d = ExplorersMapClient.data();
            return d == null ? 0 : d.x0() + d.n() * d.step() / 2.0;
        }

        private static double centreZ() {
            ExplorersMap.Data d = ExplorersMapClient.data();
            return d == null ? 0 : d.z0() + d.n() * d.step() / 2.0;
        }

        @Override public boolean isHidden(Object e, Object ctx) { return false; }
        @Override public double getRenderX(Object e, Object ctx, float pt) { return centreX(); }
        @Override public double getRenderY(Object e, Object ctx, float pt) {
            Minecraft mc = Minecraft.getInstance();
            return mc.player == null ? 64 : mc.player.getY();
        }
        @Override public double getRenderZ(Object e, Object ctx, float pt) { return centreZ(); }
        @Override public int getInteractionBoxLeft(Object e, Object ctx, float pt) { return 0; }
        @Override public int getInteractionBoxRight(Object e, Object ctx, float pt) { return 0; }
        @Override public int getInteractionBoxTop(Object e, Object ctx, float pt) { return 0; }
        @Override public int getInteractionBoxBottom(Object e, Object ctx, float pt) { return 0; }
        @Override public int getRenderBoxLeft(Object e, Object ctx, float pt) { return -100000; }
        @Override public int getRenderBoxRight(Object e, Object ctx, float pt) { return 100000; }
        @Override public int getRenderBoxTop(Object e, Object ctx, float pt) { return -100000; }
        @Override public int getRenderBoxBottom(Object e, Object ctx, float pt) { return 100000; }
        @Override public int getLeftSideLength(Object e, Minecraft mc) { return 0; }
        @Override public String getMenuName(Object e) { return "Explorer's Map"; }
        @Override public String getFilterName(Object e) { return "Explorer's Map"; }
        @Override public int getMenuTextFillLeftPadding(Object e) { return 0; }
        @Override public int getRightClickTitleBackgroundColor(Object e) { return 0; }
        @Override public boolean shouldScaleBoxWithOptionalScale() { return false; }
        @Override public boolean isInteractable(MinimapElementRenderLocation location, Object e) { return false; }
    }
}
