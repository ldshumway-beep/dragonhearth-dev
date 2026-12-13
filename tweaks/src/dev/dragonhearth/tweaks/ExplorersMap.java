package dev.dragonhearth.tweaks;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import net.minecraft.core.Holder;
import net.minecraft.core.QuartPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.biome.Climate;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

/**
 * Explorer's Map, server side. A client asks for the biomes around it; the server works them out
 * from the world's own biome generator (no terrain is generated, so Terralith biomes are exact)
 * on a background thread, and sends back a coarse grid: one cell per {@code step} blocks.
 */
final class ExplorersMap {
    private ExplorersMap() {}

    static final int MAX_CELLS = 256;

    record Request(int radius) implements CustomPacketPayload {
        static final Type<Request> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(DragonhearthTweaks.MOD_ID, "explorers_map_request"));
        static final StreamCodec<FriendlyByteBuf, Request> CODEC = CustomPacketPayload.codec(
                (r, b) -> b.writeVarInt(r.radius()), b -> new Request(b.readVarInt()));

        @Override
        public Type<Request> type() {
            return TYPE;
        }
    }

    /** cells[j * n + i] is a palette index; water[index] says whether that biome is drawn as water. */
    record Data(String dim, int x0, int z0, int step, int n, boolean[] water, byte[] cells) implements CustomPacketPayload {
        static final Type<Data> TYPE = new Type<>(
                ResourceLocation.fromNamespaceAndPath(DragonhearthTweaks.MOD_ID, "explorers_map_data"));
        static final StreamCodec<FriendlyByteBuf, Data> CODEC = CustomPacketPayload.codec(Data::write, Data::read);

        private void write(FriendlyByteBuf b) {
            b.writeUtf(dim);
            b.writeInt(x0);
            b.writeInt(z0);
            b.writeVarInt(step);
            b.writeVarInt(n);
            b.writeVarInt(water.length);
            for (boolean w : water) {
                b.writeBoolean(w);
            }
            b.writeByteArray(cells);
        }

        private static Data read(FriendlyByteBuf b) {
            String dim = b.readUtf();
            int x0 = b.readInt();
            int z0 = b.readInt();
            int step = b.readVarInt();
            int n = b.readVarInt();
            int pl = b.readVarInt();
            boolean[] water = new boolean[pl];
            for (int i = 0; i < pl; i++) {
                water[i] = b.readBoolean();
            }
            byte[] cells = b.readByteArray();
            return new Data(dim, x0, z0, step, n, water, cells);
        }

        @Override
        public Type<Data> type() {
            return TYPE;
        }
    }

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "Dragonhearth Explorer's Map");
        t.setDaemon(true);
        t.setPriority(Thread.MIN_PRIORITY);
        return t;
    });
    private static final Map<UUID, Long> LAST = new ConcurrentHashMap<>();

    static void register(IEventBus modBus) {
        modBus.addListener(ExplorersMap::onRegisterPayloads);
    }

    private static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar r = event.registrar("1").optional();
        r.playToServer(Request.TYPE, Request.CODEC, ExplorersMap::onRequest);
        r.playToClient(Data.TYPE, Data.CODEC, (data, ctx) -> ctx.enqueueWork(() -> ExplorersMapClient.receive(data)));
    }

    private static void onRequest(Request req, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!DragonhearthTweaks.EXPLORERS_MAP_ENABLED.get() || !(ctx.player() instanceof ServerPlayer player)) {
                return;
            }
            long now = System.currentTimeMillis();
            Long last = LAST.get(player.getUUID());
            if (last != null && now - last < 3000L) {
                return;
            }
            LAST.put(player.getUUID(), now);

            int radius = Mth.clamp(req.radius(), 128, DragonhearthTweaks.EXPLORERS_MAP_MAX_RADIUS.get());
            int step = Math.max(4, (int) Math.ceil(2.0 * radius / MAX_CELLS));
            step = (step + 3) / 4 * 4;
            int n = Math.min(MAX_CELLS, (int) Math.ceil(2.0 * radius / step));
            n += n & 1;
            ServerLevel level = player.serverLevel();
            int cx = Math.floorDiv(player.getBlockX(), step) * step;
            int cz = Math.floorDiv(player.getBlockZ(), step) * step;
            int x0 = cx - n / 2 * step;
            int z0 = cz - n / 2 * step;
            BiomeSource source = level.getChunkSource().getGenerator().getBiomeSource();
            Climate.Sampler sampler = level.getChunkSource().randomState().sampler();
            int qy = QuartPos.fromBlock(level.getMaxBuildHeight() - 1);
            String dim = level.dimension().location().toString();
            MinecraftServer server = level.getServer();
            final int fStep = step;
            final int fN = n;

            WORKER.execute(() -> {
                try {
                    Data data = compute(source, sampler, qy, dim, x0, z0, fStep, fN);
                    server.execute(() -> {
                        if (!player.hasDisconnected()) {
                            PacketDistributor.sendToPlayer(player, data);
                        }
                    });
                } catch (RuntimeException ex) {
                    System.err.println("[dragonhearth_tweaks] Explorer's Map failed: " + ex);
                }
            });
        });
    }

    private static Data compute(BiomeSource source, Climate.Sampler sampler, int qy, String dim,
                                int x0, int z0, int step, int n) {
        Map<Holder<Biome>, Integer> palette = new IdentityHashMap<>();
        boolean[] water = new boolean[256];
        byte[] cells = new byte[n * n];
        int half = step / 2;
        for (int j = 0; j < n; j++) {
            int qz = QuartPos.fromBlock(z0 + j * step + half);
            for (int i = 0; i < n; i++) {
                int qx = QuartPos.fromBlock(x0 + i * step + half);
                Holder<Biome> biome = source.getNoiseBiome(qx, qy, qz, sampler);
                Integer idx = palette.get(biome);
                if (idx == null) {
                    idx = Math.min(palette.size(), 255);
                    palette.put(biome, idx);
                    water[idx] = biome.is(BiomeTags.WATER_ON_MAP_OUTLINES);
                }
                cells[j * n + i] = (byte) (int) idx;
            }
        }
        boolean[] trimmed = new boolean[Math.min(palette.size(), 256)];
        System.arraycopy(water, 0, trimmed, 0, trimmed.length);
        return new Data(dim, x0, z0, step, n, trimmed, cells);
    }
}
