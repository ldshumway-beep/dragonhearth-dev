package dev.dragonhearth.tweaks;

import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

/**
 * Longer days using NeoForge's own "day time per tick" (Level#setDayTimePerTick). The server advances the
 * clock by a fraction of a tick each tick, and NeoForge sends that rate to players, so their games
 * predict the sun's position correctly instead of being corrected backwards every second.
 * NeoForge saves the rate in level.dat; -1 means vanilla speed.
 */
final class DayLength {
    private DayLength() {}

    static void register() {
        NeoForge.EVENT_BUS.addListener(DayLength::onServerStarted);
    }

    private static void onServerStarted(ServerStartedEvent event) {
        double multiplier = DragonhearthTweaks.DAY_LENGTH_MULTIPLIER.get();
        float perTick = multiplier > 1.0001D ? (float) (1.0D / multiplier) : -1.0F;
        for (ServerLevel level : event.getServer().getAllLevels()) {
            if (level.getDayTimePerTick() != perTick) {
                level.setDayTimePerTick(perTick);
            }
        }
    }
}
