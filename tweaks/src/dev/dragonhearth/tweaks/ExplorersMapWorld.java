package dev.dragonhearth.tweaks;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import xaero.map.MapProcessor;
import xaero.map.WorldMap;
import xaero.map.WorldMapSession;
import xaero.map.element.render.ElementReader;
import xaero.map.element.render.ElementRenderInfo;
import xaero.map.element.render.ElementRenderLocation;
import xaero.map.element.render.ElementRenderProvider;
import xaero.map.element.render.ElementRenderer;
import xaero.map.graphics.renderer.multitexture.MultiTextureRenderTypeRendererProvider;
import xaero.map.region.MapRegion;
import xaero.map.region.MapTileChunk;

/**
 * Explorer's Map on Xaero's World Map (the full-screen M map), plus the "has the player mapped this
 * chunk?" lookup used by both maps, so chunks Xaero has a picture of always win over the treasure map.
 * Only loaded on the client when Xaero's World Map is installed.
 */
final class ExplorersMapWorld {
    private ExplorersMapWorld() {}

    private static boolean registered;
    private static boolean failed;
    private static int tries;
    private static final Object ELEMENT = new Object();

    static void ensureRegistered() {
        if (registered || failed || tries++ % 100 != 0) {
            return;
        }
        try {
            if (WorldMap.mapElementRenderHandler == null) {
                return;
            }
            WorldMap.mapElementRenderHandler.add(new Layer());
            registered = true;
        } catch (RuntimeException | LinkageError ex) {
            failed = true;
            System.err.println("[dragonhearth_tweaks] Explorer's Map could not hook into Xaero's World Map: " + ex);
        }
    }

    /**
     * True if Xaero's World Map has map data for this chunk. When a region of the map isn't loaded
     * in memory right now, any region that has ever had terrain counts as mapped (we don't know which
     * of its chunks, so we stay out of the way).
     */
    static boolean isMapped(int chunkX, int chunkZ) {
        try {
            WorldMapSession session = WorldMapSession.getCurrentSession();
            if (session == null) {
                return false;
            }
            MapProcessor mp = session.getMapProcessor();
            if (mp == null) {
                return false;
            }
            MapRegion region = mp.getLeafMapRegion(mp.getCurrentCaveLayer(), chunkX >> 5, chunkZ >> 5, false);
            if (region == null) {
                return false;
            }
            if (!region.isLoaded()) {
                return region.hasHadTerrain();
            }
            MapTileChunk tc = region.getChunk((chunkX >> 2) & 7, (chunkZ >> 2) & 7);
            return tc != null && tc.getTile(chunkX & 3, chunkZ & 3) != null;
        } catch (RuntimeException ex) {
            return false;
        }
    }

    private static final class Layer extends ElementRenderer<Object, Object, Layer> {
        Layer() {
            super(null, new Provider(), new Reader());
        }

        @Override
        public int getOrder() {
            return -1000;
        }

        @Override
        public boolean shouldRender(ElementRenderLocation location, boolean shadow) {
            return location == ElementRenderLocation.WORLD_MAP && !shadow;
        }

        @Override
        public void preRender(ElementRenderInfo info, MultiBufferSource.BufferSource bs,
                              MultiTextureRenderTypeRendererProvider p, boolean shadow) {
        }

        @Override
        public void postRender(ElementRenderInfo info, MultiBufferSource.BufferSource bs,
                               MultiTextureRenderTypeRendererProvider p, boolean shadow) {
        }

        @Override
        public void renderElementShadow(Object e, boolean hovered, float optionalScale, double partialX, double partialY,
                                        ElementRenderInfo info, GuiGraphics gg, MultiBufferSource.BufferSource bs,
                                        MultiTextureRenderTypeRendererProvider p) {
        }

        @Override
        public boolean renderElement(Object e, boolean hovered, double optionalScale, float partialTicks,
                                     double partialX, double partialY, ElementRenderInfo info, GuiGraphics gg,
                                     MultiBufferSource.BufferSource bs, MultiTextureRenderTypeRendererProvider p) {
            if (info.cave || info.mapDimension == null) {
                return false;
            }
            ExplorersMap.Data d = ExplorersMapClient.data();
            if (d == null || !d.dim().equals(info.mapDimension.location().toString())) {
                return false;
            }
            ResourceLocation tex = ExplorersMapClient.prepareTexture();
            if (tex == null) {
                return false;
            }
            float half = d.n() * d.step() / 2.0F;
            PoseStack pose = gg.pose();
            pose.pushPose();
            pose.translate((float) partialX, (float) partialY, 0.0F);
            // The world map draws elements in screen units; info.scale is screen units per block.
            pose.scale((float) info.scale, (float) info.scale, 1.0F);
            ExplorersMapClient.drawQuad(pose, bs, tex, half);
            pose.popPose();
            return true;
        }
    }

    private static final class Provider extends ElementRenderProvider<Object, Object> {
        private boolean given;

        @Override
        public void begin(ElementRenderLocation location, Object ctx) {
            given = !DragonhearthTweaks.EXPLORERS_MAP_ENABLED.get() || ExplorersMapClient.data() == null;
        }

        @Override
        public boolean hasNext(ElementRenderLocation location, Object ctx) {
            return !given;
        }

        @Override
        public Object getNext(ElementRenderLocation location, Object ctx) {
            given = true;
            return ELEMENT;
        }

        @Override
        public void end(ElementRenderLocation location, Object ctx) {
        }
    }

    private static final class Reader extends ElementReader<Object, Object, Layer> {
        @Override public boolean isHidden(Object e, Object ctx) { return false; }
        @Override public double getRenderX(Object e, Object ctx, float pt) { return ExplorersMapClient.centreX(); }
        @Override public double getRenderZ(Object e, Object ctx, float pt) { return ExplorersMapClient.centreZ(); }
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
        @Override public boolean isInteractable(ElementRenderLocation location, Object e) { return false; }
        @Override public boolean isOnScreen(Object e, double cameraX, double cameraZ, int width, int height,
                                            double scale, double screenSizeBasedScale, double coordScale,
                                            Object ctx, float pt) { return true; }
    }
}
