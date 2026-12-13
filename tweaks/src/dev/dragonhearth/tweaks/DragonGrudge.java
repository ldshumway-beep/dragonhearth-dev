package dev.dragonhearth.tweaks;

import java.util.UUID;

import net.magister.liberanimalium.chassis.FaunaBase;
import net.magister.liberanimalium.fauna.core.FaunaMind;
import java.util.Collection;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * Only loaded when Fauna Engine (Book of Dragons) is installed.
 *
 * Fauna Engine wipes a dragon's live read of a player who dies within its sight range, but keeps
 * its long-term opinion of them (anger, fear, trust, taming progress). So a wild dragon that was
 * angry at you stays angry after you die and come back.
 *
 * Here, when a player dies, every loaded WILD dragon forgets that player completely: anger, fear,
 * trust and taming progress, so the next attempt starts fresh. Tamed dragons are not touched.
 */
final class DragonGrudge {
    private DragonGrudge() {}

    static void register() {
        NeoForge.EVENT_BUS.addListener(DragonGrudge::onDeath);
        NeoForge.EVENT_BUS.addListener(DragonGrudge::onCommands);
    }

    /** /dragonforgive [players]: every loaded wild dragon forgets those players (default: yourself). Ops only. */
    private static void onCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> d = event.getDispatcher();
        d.register(Commands.literal("dragonforgive")
                .requires(src -> src.hasPermission(2))
                .executes(ctx -> run(ctx.getSource(), java.util.List.of(ctx.getSource().getPlayerOrException())))
                .then(Commands.argument("players", EntityArgument.players())
                        .executes(ctx -> run(ctx.getSource(), EntityArgument.getPlayers(ctx, "players")))));
    }

    private static int run(CommandSourceStack src, Collection<ServerPlayer> players) {
        int dragons = 0;
        for (ServerPlayer p : players) {
            dragons = forgetEverywhere(p.getServer(), p.getUUID());
        }
        final int n = dragons;
        final int count = players.size();
        src.sendSuccess(() -> Component.literal("Wild dragons forgot " + count + " player(s). Dragons checked: " + n), true);
        return n;
    }

    private static int forgetEverywhere(MinecraftServer server, UUID id) {
        int n = 0;
        if (server == null) {
            return 0;
        }
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity e : level.getAllEntities()) {
                if (e instanceof FaunaBase fauna && !fauna.isTame()) {
                    try {
                        forgive(fauna, id);
                        n++;
                    } catch (RuntimeException ex) {
                        System.err.println("[dragonhearth_tweaks] could not clear dragon memory: " + ex);
                    }
                }
            }
        }
        return n;
    }

    private static void onDeath(LivingDeathEvent event) {
        if (!DragonhearthTweaks.DRAGON_FORGIVE_ON_DEATH.get()) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        UUID id = player.getUUID();
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity e : level.getAllEntities()) {
                if (e instanceof FaunaBase fauna) {
                    try {
                        forgive(fauna, id);
                    } catch (RuntimeException ex) {
                        System.err.println("[dragonhearth_tweaks] could not clear dragon grudge: " + ex);
                    }
                }
            }
        }
    }

    private static void forgive(FaunaBase fauna, UUID id) {
        if (fauna.isTame()) {
            return;
        }
        FaunaMind mind = fauna.faunaMind();
        if (mind == null) {
            return;
        }
        // false = also drop the long-term opinion (anger, fear, trust, taming progress).
        mind.forget(id, false);
    }
}
