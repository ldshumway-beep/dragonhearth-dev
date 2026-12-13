package dev.dragonhearth.tweaks;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ExplosionEvent;

/**
 * Small server tweaks for the Dragonhearth pack.
 *
 * Creeper craters: a creeper's blast still hurts and knocks back exactly like vanilla,
 * but it only breaks blocks within a smaller radius of the explosion centre.
 *
 * Champions: only hostile mobs can become champions (see ChampionsCompat).
 *
 * Sun burn: chosen modded mobs (the Door Knight) burn in daylight like zombies (see SunBurn).
 *
 * Dragons: a player's death resets wild dragons' anger and taming progress; tamed dragons keep everything (see DragonGrudge).
 * Explorer's Map: treasure-map biome layer on Xaero's minimap (see ExplorersMap).
 */
@Mod(DragonhearthTweaks.MOD_ID)
public final class DragonhearthTweaks {
    public static final String MOD_ID = "dragonhearth_tweaks";

    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue CREEPER_ENABLED;
    private static final ModConfigSpec.DoubleValue CREEPER_BLOCK_RADIUS;
    static final ModConfigSpec.BooleanValue CHAMPIONS_HOSTILE_ONLY;
    static final ModConfigSpec.BooleanValue SUN_BURN_ENABLED;
    static final ModConfigSpec.ConfigValue<List<? extends String>> SUN_BURN_MOBS;
    static final ModConfigSpec.BooleanValue DRAGON_FORGIVE_ON_DEATH;
    static final ModConfigSpec.BooleanValue EXPLORERS_MAP_ENABLED;
    static final ModConfigSpec.IntValue EXPLORERS_MAP_MAX_RADIUS;
    static final ModConfigSpec.DoubleValue DAY_LENGTH_MULTIPLIER;
    static final ModConfigSpec.BooleanValue KIT_ENABLED;
    static final ModConfigSpec.IntValue KIT_COOLDOWN_MINUTES;
    static final ModConfigSpec.ConfigValue<List<? extends String>> KIT_ITEMS;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.translation("dragonhearth_tweaks.configuration.creeper").push("creeper");
        CREEPER_ENABLED = b
                .comment("Limit how far creeper explosions break blocks. Damage and knockback are unchanged.")
                .translation("dragonhearth_tweaks.configuration.creeper.enabled").define("enabled", true);
        CREEPER_BLOCK_RADIUS = b
                .comment("Blocks farther than this many blocks from the centre of a creeper blast are not broken.",
                         "Vanilla creepers break blocks out to roughly 3-5 blocks. 0 = creepers break no blocks.")
                .translation("dragonhearth_tweaks.configuration.creeper.blockRadius").defineInRange("blockRadius", 2.0D, 0.0D, 16.0D);
        b.pop();
        b.translation("dragonhearth_tweaks.configuration.champions").push("champions");
        CHAMPIONS_HOSTILE_ONLY = b
                .comment("Only hostile mobs (zombies, skeletons, modded monsters, bosses...) can become Champions.",
                         "Fish, bats, farm animals, pets and villagers always stay normal. Needs the Champions mod.")
                .translation("dragonhearth_tweaks.configuration.champions.hostileOnly").define("hostileOnly", true);
        b.pop();
        b.translation("dragonhearth_tweaks.configuration.sunBurn").push("sunBurn");
        SUN_BURN_ENABLED = b
                .comment("Make the mobs listed below burn in daylight like zombies (a helmet protects them).")
                .translation("dragonhearth_tweaks.configuration.sunBurn.enabled").define("enabled", true);
        SUN_BURN_MOBS = b
                .comment("Entity IDs that should burn in the sun.")
                .translation("dragonhearth_tweaks.configuration.sunBurn.mobs").defineListAllowEmpty("mobs",
                        List.of("born_in_chaos_v1:door_knight", "born_in_chaos_v1:door_knight_not_despawn"),
                        () -> "", o -> o instanceof String);
        b.pop();
        b.translation("dragonhearth_tweaks.configuration.dragons").push("dragons");
        DRAGON_FORGIVE_ON_DEATH = b
                .comment("When a player dies, wild Book of Dragons dragons forget that player completely:",
                         "anger and taming progress both reset. Tamed dragons are not affected. Needs Fauna Engine.")
                .translation("dragonhearth_tweaks.configuration.dragons.forgiveOnDeath").define("forgiveOnDeath", true);
        b.pop();
        b.translation("dragonhearth_tweaks.configuration.explorersMap").push("explorersMap");
        EXPLORERS_MAP_ENABLED = b
                .comment("Explorer's Map (experimental): whether the server answers players' map requests at all.",
                         "Each player must also turn it on in their own config/dragonhearth_tweaks-client.toml",
                         "([explorersMap] enabled = true); it is off for everyone by default.")
                .translation("dragonhearth_tweaks.configuration.explorersMap.enabled").define("enabled", true);
        EXPLORERS_MAP_MAX_RADIUS = b
                .comment("Largest radius in blocks the server will chart for one player.")
                .translation("dragonhearth_tweaks.configuration.explorersMap.maxRadius").defineInRange("maxRadius", 2048, 256, 4096);
        b.pop();
        b.translation("dragonhearth_tweaks.configuration.dayLength").push("dayLength");
        DAY_LENGTH_MULTIPLIER = b
                .comment("How many times longer a day/night cycle lasts than vanilla's 20 minutes (3 = 60-minute days).",
                         "Uses NeoForge's built-in day speed, which players' games predict smoothly (no sun or shadow jitter).",
                         "1 = vanilla. Applied when the server starts.")
                .translation("dragonhearth_tweaks.configuration.dayLength.multiplier").defineInRange("multiplier", 3.0D, 1.0D, 24.0D);
        b.pop();
        b.translation("dragonhearth_tweaks.configuration.starterKit").push("starterKit");
        KIT_ENABLED = b.comment("Players can type /kit to get a starter kit.")
                .translation("dragonhearth_tweaks.configuration.starterKit.enabled").define("enabled", true);
        KIT_COOLDOWN_MINUTES = b.comment("Real-time minutes a player must wait between kits.")
                .translation("dragonhearth_tweaks.configuration.starterKit.cooldownMinutes").defineInRange("cooldownMinutes", 20, 0, 10080);
        KIT_ITEMS = b.comment("Items in the kit, as \"namespace:item count\".")
                .translation("dragonhearth_tweaks.configuration.starterKit.items")
                .defineListAllowEmpty("items", StarterKit.DEFAULT_ITEMS, () -> "minecraft:bread 16", o -> o instanceof String);
        b.pop();
        SPEC = b.build();
    }

    public DragonhearthTweaks(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.COMMON, SPEC);
        NeoForge.EVENT_BUS.addListener(DragonhearthTweaks::onDetonate);
        if (ModList.get().isLoaded("champions")) {
            ChampionsCompat.register();
        }
        SunBurn.register();
        DayLength.register();
        StarterKit.register();
        if (ModList.get().isLoaded("faunaengine")) {
            DragonGrudge.register();
        }
        ExplorersMap.register(modBus);
        if (isClient()) {
            ExplorersMapClient.register();
            if (ModList.get().isLoaded("petrichor")) {
                RainSoundCatchup.register();
                LightningSkyBoxFix.register();
            }
            container.registerConfig(ModConfig.Type.CLIENT, FtbSidebarCentering.SPEC);
            ConfigScreenSetup.register(container);
            PerformancePreset.register();
            NameTagClarity.register();
        }
    }

    /** True on a game client; false on a dedicated server, where the client classes don't exist. */
    private static boolean isClient() {
        // Read FMLEnvironment.dist by name. Never touch a client class here: on a dedicated
        // server NeoForge throws when anything even tries to load one.
        try {
            Object dist = net.neoforged.fml.loading.FMLEnvironment.class.getField("dist").get(null);
            return dist != null && "CLIENT".equals(dist.toString());
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    private static void onDetonate(ExplosionEvent.Detonate event) {
        if (!CREEPER_ENABLED.get()) {
            return;
        }
        Entity source = event.getExplosion().getDirectSourceEntity();
        if (!(source instanceof Creeper)) {
            return;
        }
        double radius = CREEPER_BLOCK_RADIUS.get();
        double maxDistSqr = radius * radius;
        Vec3 c = event.getExplosion().center();
        List<BlockPos> blocks = event.getAffectedBlocks();
        blocks.removeIf(pos -> pos.distToCenterSqr(c.x, c.y, c.z) > maxDistSqr);
    }
}
