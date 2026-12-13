package dev.dragonhearth.tweaks;

import com.seibel.distanthorizons.api.DhApi;
import com.seibel.distanthorizons.api.enums.config.EDhApiHorizontalQuality;
import com.seibel.distanthorizons.api.enums.config.EDhApiMaxHorizontalResolution;
import com.seibel.distanthorizons.api.enums.config.EDhApiVerticalQuality;
import com.seibel.distanthorizons.api.interfaces.config.IDhApiConfig;
import com.seibel.distanthorizons.api.interfaces.config.client.IDhApiGraphicsConfig;

/**
 * Distant Horizons part of the Steam Deck preset. Uses DH's API overrides, which sit on top of the
 * player's own DH settings without changing them; clearing them puts the player's settings back.
 * Only loaded when Distant Horizons is installed.
 */
final class DhPreset {
    private DhPreset() {}

    /** Returns false if DH isn't ready yet (try again next tick). */
    static boolean apply(boolean deck) {
        IDhApiConfig configs = DhApi.Delayed.configs;
        if (configs == null) {
            return false;
        }
        IDhApiGraphicsConfig g = configs.graphics();
        if (deck) {
            g.chunkRenderDistance().setValue(64);
            g.horizontalQuality().setValue(EDhApiHorizontalQuality.LOW);
            g.verticalQuality().setValue(EDhApiVerticalQuality.LOW);
            g.maxHorizontalResolution().setValue(EDhApiMaxHorizontalResolution.TWO_BLOCKS);
            configs.multiThreading().threadCount().setValue(2);
        } else {
            g.chunkRenderDistance().clearValue();
            g.horizontalQuality().clearValue();
            g.verticalQuality().clearValue();
            g.maxHorizontalResolution().clearValue();
            configs.multiThreading().threadCount().clearValue();
        }
        return true;
    }
}
