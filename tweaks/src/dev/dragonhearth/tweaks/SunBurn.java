package dev.dragonhearth.tweaks;

import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * Makes chosen mobs burn in daylight exactly like vanilla zombies do
 * (same light / sky / rain / water checks, and a helmet protects them).
 * Used for Born in Chaos's Door Knight, which is coded as a plain Monster and never burns.
 */
final class SunBurn {
    private SunBurn() {}

    private static Set<String> ids;
    private static final Map<EntityType<?>, Boolean> CACHE = new IdentityHashMap<>();

    static void register() {
        NeoForge.EVENT_BUS.addListener(SunBurn::onTick);
    }

    private static boolean burns(EntityType<?> type) {
        if (ids == null) {
            ids = new HashSet<>(DragonhearthTweaks.SUN_BURN_MOBS.get());
        }
        return CACHE.computeIfAbsent(type, t -> {
            ResourceLocation key = EntityType.getKey(t);
            return key != null && ids.contains(key.toString());
        });
    }

    private static void onTick(EntityTickEvent.Post event) {
        Entity entity = event.getEntity();
        Level level = entity.level();
        if (level.isClientSide || !(entity instanceof Mob mob) || !mob.isAlive()) {
            return;
        }
        if (!DragonhearthTweaks.SUN_BURN_ENABLED.get() || !burns(mob.getType())) {
            return;
        }
        if (!isSunBurnTick(mob, level)) {
            return;
        }
        if (!mob.getItemBySlot(EquipmentSlot.HEAD).isEmpty()) {
            return; // like zombies: a helmet keeps the sun off
        }
        mob.igniteForSeconds(8.0F);
    }

    /** Same test as vanilla Mob#isSunBurnTick. */
    private static boolean isSunBurnTick(Mob mob, Level level) {
        if (!level.isDay()) {
            return false;
        }
        float light = mob.getLightLevelDependentMagicValue();
        BlockPos eyes = BlockPos.containing(mob.getX(), mob.getEyeY(), mob.getZ());
        boolean wet = mob.isInWaterRainOrBubble() || mob.isInPowderSnow || mob.wasInPowderSnow;
        return light > 0.5F
                && mob.getRandom().nextFloat() * 30.0F < (light - 0.4F) * 2.0F
                && !wet
                && level.canSeeSky(eyes);
    }
}
