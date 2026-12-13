package dev.dragonhearth.tweaks;

import java.util.Collection;
import java.util.List;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/**
 * /kit — any player gets a small starter kit (food, armor, a weapon), then has to wait out a cooldown.
 * /kit reset [players] (ops) clears the cooldown. Items and cooldown are in dragonhearth_tweaks-common.toml.
 * The last-used time is kept in the player's persisted data, so dying doesn't reset the cooldown.
 */
final class StarterKit {
    private static final String TAG = "dragonhearth_kit_last_used";

    static final List<String> DEFAULT_ITEMS = List.of(
            "minecraft:stone_sword 1",
            "minecraft:leather_helmet 1",
            "minecraft:leather_chestplate 1",
            "minecraft:leather_leggings 1",
            "minecraft:leather_boots 1",
            "minecraft:bread 16",
            "minecraft:cooked_beef 8");

    private StarterKit() {}

    static void register() {
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> registerCommands(e.getDispatcher()));
    }

    private static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("kit")
                .executes(ctx -> claim(ctx.getSource().getPlayerOrException()))
                .then(Commands.literal("reset").requires(src -> src.hasPermission(2))
                        .executes(ctx -> reset(ctx.getSource(), List.of(ctx.getSource().getPlayerOrException())))
                        .then(Commands.argument("players", EntityArgument.players())
                                .executes(ctx -> reset(ctx.getSource(), EntityArgument.getPlayers(ctx, "players"))))));
    }

    private static int claim(ServerPlayer player) {
        if (!DragonhearthTweaks.KIT_ENABLED.get()) {
            player.sendSystemMessage(Component.literal("Starter kits are turned off on this server.").withStyle(ChatFormatting.RED));
            return 0;
        }
        long now = System.currentTimeMillis();
        long cooldownMs = DragonhearthTweaks.KIT_COOLDOWN_MINUTES.get() * 60_000L;
        long last = persisted(player).getLong(TAG);
        if (last > 0 && now - last < cooldownMs) {
            player.sendSystemMessage(Component.literal("You can use /kit again in " + format(cooldownMs - (now - last)) + ".")
                    .withStyle(ChatFormatting.YELLOW));
            return 0;
        }
        for (String entry : DragonhearthTweaks.KIT_ITEMS.get()) {
            ItemStack stack = parse(entry);
            if (!stack.isEmpty() && !player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
        }
        persisted(player).putLong(TAG, now);
        String again = cooldownMs > 0 ? " Available again in " + format(cooldownMs) + "." : "";
        player.sendSystemMessage(Component.literal("Here's your starter kit!" + again).withStyle(ChatFormatting.GREEN));
        return 1;
    }

    private static int reset(CommandSourceStack source, Collection<ServerPlayer> players) {
        for (ServerPlayer p : players) {
            persisted(p).remove(TAG);
        }
        source.sendSuccess(() -> Component.literal("Reset the /kit cooldown for " + players.size() + " player(s)."), true);
        return players.size();
    }

    /** NeoForge copies this sub-tag to the new player entity on death and dimension change. */
    private static CompoundTag persisted(Player player) {
        CompoundTag data = player.getPersistentData();
        if (!data.contains(Player.PERSISTED_NBT_TAG)) {
            data.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        }
        return data.getCompound(Player.PERSISTED_NBT_TAG);
    }

    /** "namespace:item count", e.g. "minecraft:bread 16". Unknown items are skipped. */
    static ItemStack parse(String entry) {
        String[] parts = entry.trim().split("\\s+");
        ResourceLocation id = ResourceLocation.tryParse(parts[0]);
        if (id == null) {
            return ItemStack.EMPTY;
        }
        Item item = BuiltInRegistries.ITEM.get(id);
        if (item == Items.AIR) {
            return ItemStack.EMPTY;
        }
        int count = 1;
        if (parts.length > 1) {
            try {
                count = Math.max(1, Integer.parseInt(parts[1]));
            } catch (NumberFormatException ignored) {
            }
        }
        return new ItemStack(item, count);
    }

    private static String format(long ms) {
        long seconds = (ms + 999) / 1000;
        long minutes = seconds / 60;
        seconds %= 60;
        return minutes > 0 ? minutes + "m " + seconds + "s" : seconds + "s";
    }
}
