package dev.dragonhearth.tweaks;

import dev.architectury.event.EventResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.monster.Enemy;
import top.theillusivec4.champions.api.event.ChampionEvents;

/**
 * Only loaded when Champions is installed. Stops non-hostile mobs (fish, bats,
 * farm animals, pets, villagers) from becoming champions.
 */
final class ChampionsCompat {
    private ChampionsCompat() {}

    static void register() {
        ChampionEvents.SPAWN.register((champion, tier, context) -> {
            if (!DragonhearthTweaks.CHAMPIONS_HOSTILE_ONLY.get()) {
                return EventResult.pass();
            }
            LivingEntity entity = champion.entity();
            if (entity == null || isHostile(entity)) {
                return EventResult.pass();
            }
            return EventResult.interruptFalse();
        });
    }

    static boolean isHostile(LivingEntity entity) {
        return entity instanceof Enemy || entity.getType().getCategory() == MobCategory.MONSTER;
    }
}
