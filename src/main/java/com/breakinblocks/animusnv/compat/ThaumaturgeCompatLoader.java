package com.breakinblocks.animusnv.compat;

import com.breakinblocks.animusnv.Animus;
import net.neoforged.bus.api.IEventBus;

public class ThaumaturgeCompatLoader {

    public static void registerDeferred(IEventBus modEventBus) {
        ThaumaturgeCompat.registerDeferred(modEventBus);
        Animus.LOGGER.debug("Registered Thaumaturge compatibility deferred registries");
    }
}
