package dev.dragonhearth.tweaks;

import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import snownee.jade.api.Accessor;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IWailaClientRegistration;

/**
 * Client only. Trap blocks that look exactly like a valuable block (Born in Chaos's termite-infested
 * diamond ore, Twilight Forest's fake diamond and gold blocks, vanilla's silverfish-infested stone)
 * show in Jade as the block they imitate, so the popup doesn't give the trap away.
 * Players in creative or spectator mode still see the real block.
 */
final class JadeDisguise {
    private static final Map<ResourceLocation, Block> FAKES = Map.of(
            ResourceLocation.parse("born_in_chaos_v1:infected_diamond_ore"), Blocks.DIAMOND_ORE,
            ResourceLocation.parse("born_in_chaos_v1:infected_deepslate_diamond_ore"), Blocks.DEEPSLATE_DIAMOND_ORE,
            ResourceLocation.parse("twilightforest:fake_diamond"), Blocks.DIAMOND_BLOCK,
            ResourceLocation.parse("twilightforest:fake_gold"), Blocks.GOLD_BLOCK);

    private JadeDisguise() {}

    static void install(IWailaClientRegistration registration) {
        registration.addRayTraceCallback((hit, accessor, original) -> {
            if (!(accessor instanceof BlockAccessor block) || !FtbSidebarCentering.HIDE_TRAPS.get()) {
                return accessor;
            }
            Player player = Minecraft.getInstance().player;
            if (player == null || player.isCreative() || player.isSpectator()) {
                return accessor;
            }
            Block looksLike = disguiseFor(block.getBlock());
            if (looksLike == null) {
                return accessor;
            }
            return registration.blockAccessor().from(block)
                    .blockState(looksLike.defaultBlockState())
                    .blockEntity((net.minecraft.world.level.block.entity.BlockEntity) null)
                    .build();
        });
    }

    private static Block disguiseFor(Block block) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(block);
        Block fake = FAKES.get(id);
        if (fake != null) {
            return fake;
        }
        // vanilla silverfish blocks: minecraft:infested_stone -> minecraft:stone, etc.
        if ("minecraft".equals(id.getNamespace()) && id.getPath().startsWith("infested_")) {
            Block real = BuiltInRegistries.BLOCK.get(ResourceLocation.withDefaultNamespace(id.getPath().substring(9)));
            return real == Blocks.AIR ? null : real;
        }
        return null;
    }
}
