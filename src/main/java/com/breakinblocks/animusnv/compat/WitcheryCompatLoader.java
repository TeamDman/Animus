package com.breakinblocks.animusnv.compat;

import com.breakinblocks.animusnv.Animus;
import net.neoforged.bus.api.IEventBus;

public class WitcheryCompatLoader {

    public static void registerDeferred(IEventBus modEventBus) {
        WitcheryCompat.registerDeferred(modEventBus);
        Animus.LOGGER.debug("Registered Witchery compatibility deferred registries");
    }
}
