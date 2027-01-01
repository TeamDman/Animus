package com.breakinblocks.animusnv.compat;

import com.breakinblocks.animusnv.Animus;
import net.neoforged.bus.api.IEventBus;

public class OccultismCompatLoader {

    public static void registerDeferred(IEventBus modEventBus) {
        OccultismCompat.registerDeferred(modEventBus);
        Animus.LOGGER.debug("Registered Occultism compatibility deferred registries");
    }
}
