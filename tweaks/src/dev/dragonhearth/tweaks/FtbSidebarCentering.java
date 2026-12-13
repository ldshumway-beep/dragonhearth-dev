package dev.dragonhearth.tweaks;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Client-side settings for Dragonhearth Tweaks (shown in the in-game config screen).
 * The class name is historical: it once also centred FTB Library's button bar (removed in 1.6.1).
 */
final class FtbSidebarCentering {

    static final ModConfigSpec SPEC;
    /** Explorer's Map, per player. Off by default: each player turns it on for themselves. */
    static final ModConfigSpec.BooleanValue EXPLORERS_MAP;
    /** How much further Petrichor's rain sounds catch up to you each tick. */
    static final ModConfigSpec.DoubleValue RAIN_FOLLOW;
    static final ModConfigSpec.BooleanValue HIDE_SKY_FLASH_BOX;
    /** One-click quality preset for weaker machines such as the Steam Deck. */
    static final ModConfigSpec.EnumValue<PerformancePreset.Mode> PRESET;
    /** Jade shows trap blocks (infested diamond ore etc.) as the block they imitate, outside creative. */
    static final ModConfigSpec.BooleanValue HIDE_TRAPS;
    /** Name tags drawn without the dark box, full-bright, with a text shadow (readable with shaders). */
    static final ModConfigSpec.BooleanValue CLEAR_NAME_TAGS;
    static final ModConfigSpec.DoubleValue NAME_TAG_BACKGROUND;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.translation("dragonhearth_tweaks.configuration.myExplorersMap").push("explorersMap");
        EXPLORERS_MAP = b
                .comment("EXPERIMENTAL. Explorer's Map: fills unexplored land on Xaero's minimap and world map with a",
                         "treasure-map style biome map. Off by default; set to true to try it (only you will see it).")
                .translation("dragonhearth_tweaks.configuration.myExplorersMap.enabled").define("enabled", false);
        b.pop();
        b.translation("dragonhearth_tweaks.configuration.petrichor").push("petrichor");
        RAIN_FOLLOW = b
                .comment("Petrichor's rain sound trails behind you while you walk (it only moves 15% of the way each tick).",
                         "This moves it a further share of the remaining distance each tick. 0 = Petrichor's own",
                         "behaviour; 1 = rain sound snaps to place instantly. Lower it if the rain starts to jump around.")
                .translation("dragonhearth_tweaks.configuration.petrichor.rainFollow").defineInRange("rainFollow", 0.6, 0.0, 1.0);
        HIDE_SKY_FLASH_BOX = b
                .comment("With shaders on, skip Petrichor's sky brightening box during lightning, which shader packs",
                         "(e.g. Bliss) draw as a glowing cube around you. Bolts, thunder and the world flash stay.")
                .translation("dragonhearth_tweaks.configuration.petrichor.hideSkyFlashBox").define("hideSkyFlashBoxWithShaders", true);
        b.pop();
        b.translation("dragonhearth_tweaks.configuration.performance").push("performance");
        PRESET = b
                .comment("STEAM_DECK: render distance 8, fast graphics, fewer particles, no clouds or entity shadows,",
                         "60 FPS cap, shaders off, and a shorter, lower-detail Distant Horizons range.",
                         "Your own settings are saved first and come back when you switch to NORMAL.")
                .translation("dragonhearth_tweaks.configuration.performance.preset").defineEnum("preset", PerformancePreset.Mode.NORMAL);
        b.pop();
        b.translation("dragonhearth_tweaks.configuration.jade").push("jade");
        HIDE_TRAPS = b
                .comment("Jade shows trap blocks that imitate valuables (infested diamond ore, fake diamond/gold blocks,",
                         "silverfish stone) as the block they imitate. Creative and spectator players always see the real block.")
                .translation("dragonhearth_tweaks.configuration.jade.hideTraps").define("hideTraps", true);
        b.pop();
        b.translation("dragonhearth_tweaks.configuration.nameTags").push("nameTags");
        CLEAR_NAME_TAGS = b
                .comment("Draw player and mob name tags as bright white text with a shadow and no dark box behind them.",
                         "Fixes names going black and unreadable with some shader packs (e.g. Bliss).")
                .translation("dragonhearth_tweaks.configuration.nameTags.clear").define("clear", true);
        NAME_TAG_BACKGROUND = b
                .comment("Opacity of the box behind name tags when 'clear' is on (0 = no box, vanilla is 0.25).")
                .translation("dragonhearth_tweaks.configuration.nameTags.background").defineInRange("background", 0.0D, 0.0D, 1.0D);
        b.pop();
        SPEC = b.build();
    }

    private FtbSidebarCentering() {}
}
