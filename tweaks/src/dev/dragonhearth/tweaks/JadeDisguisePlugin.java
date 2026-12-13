package dev.dragonhearth.tweaks;

import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Jade (the block-info popup) plugin. Jade finds it by its annotation and only when Jade is installed.
 * The client work is in JadeDisguise so a dedicated server never loads client classes.
 */
@WailaPlugin(DragonhearthTweaks.MOD_ID)
public final class JadeDisguisePlugin implements IWailaPlugin {
    @Override
    public void registerClient(IWailaClientRegistration registration) {
        JadeDisguise.install(registration);
    }
}
