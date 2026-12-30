package com.breakinblocks.animusnv.worldgen;

import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import net.minecraft.core.registries.Registries;

public class AnimusWorldGenProvider {
    public static void gather(GatherDataRegistryEntriesEvent event) {
        event.add(Registries.FEATURE, AnimusConfiguredFeatures::bootstrap);
    }
}
