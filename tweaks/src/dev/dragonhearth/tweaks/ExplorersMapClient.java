package dev.dragonhearth.tweaks;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Explorer's Map, client side: asks the server for biomes about 5x the render distance around the
 * player and turns them into a treasure-map style texture. Chunks the game has loaded are left
 * transparent, so Xaero's real map shows there and the treasure map only fills unexplored land.
 */
final class ExplorersMapClient {
    private ExplorersMapClient() {}

    static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(DragonhearthTweaks.MOD_ID, "explorers_map");

    private static volatile ExplorersMap.Data data;
    private static long lastRequest;
    private static int requestedRadius;
    private static int ticks;
    private static boolean dirty = true;
    private static NativeImage image;
    private static DynamicTexture texture;
    private static boolean xaero;
    private static boolean worldMap;

    static void register() {
        xaero = ModList.get().isLoaded("xaerominimap");
        worldMap = ModList.get().isLoaded("xaeroworldmap");
        NeoForge.EVENT_BUS.addListener(ExplorersMapClient::onTick);
    }

    static void receive(ExplorersMap.Data d) {
        data = d;
        dirty = true;
    }

    static ExplorersMap.Data data() {
        return enabled() ? data : null;
    }

    /** This player's own switch (client config, off by default). */
    static boolean enabled() {
        try {
            return FtbSidebarCentering.EXPLORERS_MAP.get();
        } catch (RuntimeException ex) {
            return false;
        }
    }

    static double centreX() {
        ExplorersMap.Data d = data;
        return d == null ? 0 : d.x0() + d.n() * d.step() / 2.0;
    }

    static double centreZ() {
        ExplorersMap.Data d = data;
        return d == null ? 0 : d.z0() + d.n() * d.step() / 2.0;
    }

    /** Draws the map texture as a square of +-half units around the current pose origin. */
    static void drawQuad(PoseStack pose, MultiBufferSource.BufferSource bs, ResourceLocation tex, float half) {
        Matrix4f mat = pose.last().pose();
        RenderType type = RenderType.textSeeThrough(tex);
        VertexConsumer vc = bs.getBuffer(type);
        int light = LightTexture.FULL_BRIGHT;
        vc.addVertex(mat, -half, -half, 0).setColor(255, 255, 255, 255).setUv(0, 0).setLight(light);
        vc.addVertex(mat, -half, half, 0).setColor(255, 255, 255, 255).setUv(0, 1).setLight(light);
        vc.addVertex(mat, half, half, 0).setColor(255, 255, 255, 255).setUv(1, 1).setLight(light);
        vc.addVertex(mat, half, -half, 0).setColor(255, 255, 255, 255).setUv(1, 0).setLight(light);
        bs.endBatch(type);
    }

    /** Chunks the player has mapped (Xaero's World Map memory) or has loaded right now. */
    private static boolean explored(ClientLevel level, int chunkX, int chunkZ) {
        if (level.getChunkSource().hasChunk(chunkX, chunkZ)) {
            return true;
        }
        return worldMap && ExplorersMapWorld.isMapped(chunkX, chunkZ);
    }

    private static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.level == null) {
            data = null;
            return;
        }
        if (!enabled()) {
            data = null;
            return;
        }
        if (xaero) {
            ExplorersMapXaero.ensureRegistered();
        }
        if (worldMap) {
            ExplorersMapWorld.ensureRegistered();
        }
        if (++ticks % 20 != 0) {
            return;
        }
        dirty = true; // loaded chunks change as the player moves
        int radius = mc.options.getEffectiveRenderDistance() * 16 * 5;
        ExplorersMap.Data d = data;
        String dim = mc.level.dimension().location().toString();
        boolean need = d == null || !d.dim().equals(dim);
        if (!need) {
            double cx = d.x0() + d.n() * d.step() / 2.0;
            double cz = d.z0() + d.n() * d.step() / 2.0;
            double half = d.n() * d.step() / 2.0;
            need = Math.abs(player.getX() - cx) > half / 3 || Math.abs(player.getZ() - cz) > half / 3
                    || radius != requestedRadius;
        }
        long now = System.currentTimeMillis();
        if (need && now - lastRequest > 5000L) {
            lastRequest = now;
            requestedRadius = radius;
            try {
                PacketDistributor.sendToServer(new ExplorersMap.Request(radius));
            } catch (RuntimeException ignored) {
                // server without the map channel
            }
        }
    }

    /** Returns the texture to draw, rebuilding it if needed, or null when there's nothing to draw. */
    static ResourceLocation prepareTexture() {
        ExplorersMap.Data d = data();
        Minecraft mc = Minecraft.getInstance();
        if (d == null || mc.level == null || !d.dim().equals(mc.level.dimension().location().toString())) {
            return null;
        }
        if (image == null || image.getWidth() != d.n()) {
            if (texture != null) {
                texture.close();
            }
            image = new NativeImage(d.n(), d.n(), true);
            texture = new DynamicTexture(image);
            mc.getTextureManager().register(TEXTURE, texture);
            dirty = true;
        }
        if (dirty) {
            dirty = false;
            paint(d, mc.level);
            texture.upload();
        }
        return TEXTURE;
    }

    // Vanilla explorer-map colours (MapColor base x brightness), as ABGR for NativeImage.
    private static final int PARCHMENT = abgr(222, 205, 165);
    private static final int[] ORANGE = shades(216, 127, 51);
    private static final int[] BROWN = shades(102, 76, 51);
    private static final int LOWEST = 0, LOW = 1, NORMAL = 2, HIGH = 3;

    private static void paint(ExplorersMap.Data d, ClientLevel level) {
        int n = d.n();
        int step = d.step();
        int gi0 = Math.floorDiv(d.x0(), step);
        int gj0 = Math.floorDiv(d.z0(), step);
        int lastCx = Integer.MIN_VALUE, lastCz = Integer.MIN_VALUE;
        boolean lastExplored = false;
        for (int j = 0; j < n; j++) {
            for (int i = 0; i < n; i++) {
                int bx = d.x0() + i * step + step / 2;
                int bz = d.z0() + j * step + step / 2;
                int cx = bx >> 4, cz = bz >> 4;
                if (cx != lastCx || cz != lastCz) {
                    lastCx = cx;
                    lastCz = cz;
                    lastExplored = explored(level, cx, cz);
                }
                if (lastExplored) {
                    image.setPixelRGBA(i, j, 0);
                    continue;
                }
                image.setPixelRGBA(i, j, colour(d, i, j, gi0 + i, gj0 + j));
            }
        }
    }

    private static int colour(ExplorersMap.Data d, int i, int j, int gi, int gj) {
        int waterAround = 0;
        for (int dj = -1; dj <= 1; dj++) {
            for (int di = -1; di <= 1; di++) {
                if ((di != 0 || dj != 0) && water(d, i + di, j + dj)) {
                    waterAround++;
                }
            }
        }
        if (water(d, i, j)) {
            if (waterAround > 7) {
                if ((gj & 1) == 0) {
                    switch (Math.floorMod((gi + (int) (Mth.sin(gj) * 7.0F)) / 8, 5)) {
                        case 0, 4: return ORANGE[LOW];
                        case 1, 3: return ORANGE[NORMAL];
                        default: return ORANGE[HIGH];
                    }
                }
                return PARCHMENT;
            }
            if (waterAround > 5) return ORANGE[NORMAL];
            if (waterAround > 1) return ORANGE[LOW];
            return ORANGE[LOWEST];
        }
        if (waterAround > 0) {
            return waterAround > 3 ? BROWN[NORMAL] : BROWN[LOWEST];
        }
        // Our addition: a thin brown line where one land biome meets another.
        int here = cell(d, i, j);
        if (differentLand(d, here, i + 1, j) || differentLand(d, here, i, j + 1)) {
            return BROWN[LOW];
        }
        return PARCHMENT;
    }

    private static boolean differentLand(ExplorersMap.Data d, int here, int i, int j) {
        if (i >= d.n() || j >= d.n()) {
            return false;
        }
        int other = cell(d, i, j);
        return other != here && !d.water()[other];
    }

    private static int cell(ExplorersMap.Data d, int i, int j) {
        return d.cells()[j * d.n() + i] & 0xFF;
    }

    private static boolean water(ExplorersMap.Data d, int i, int j) {
        i = Mth.clamp(i, 0, d.n() - 1);
        j = Mth.clamp(j, 0, d.n() - 1);
        int c = cell(d, i, j);
        return c < d.water().length && d.water()[c];
    }

    private static int[] shades(int r, int g, int b) {
        int[] m = {135, 180, 220, 255};
        int[] out = new int[4];
        for (int k = 0; k < 4; k++) {
            out[k] = abgr(r * m[k] / 255, g * m[k] / 255, b * m[k] / 255);
        }
        return out;
    }

    private static int abgr(int r, int g, int b) {
        return 0xFF000000 | b << 16 | g << 8 | r;
    }
}
