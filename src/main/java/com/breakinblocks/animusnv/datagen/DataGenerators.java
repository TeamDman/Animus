package com.breakinblocks.animusnv.datagen;

import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.data.loot.LootTableProvider;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import com.klikli_dev.modonomicon.api.datagen.LanguageProviderCache;
import com.klikli_dev.modonomicon.api.datagen.NeoBookProvider;
import com.klikli_dev.modonomicon.api.datagen.research.ResearchCache;
import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.datagen.book.AnimusBookProvider;
import com.breakinblocks.animusnv.worldgen.AnimusWorldGenProvider;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = Constants.Mod.MODID)
public class DataGenerators {

    @SubscribeEvent
    public static void gatherRegistries(GatherDataRegistryEntriesEvent event) {
        AnimusWorldGenProvider.gather(event);
        event.recipe(AnimusRecipeProvider::new);
        event.lootTable(new LootTableProvider.SubProviderEntry(AnimusLootTableProvider::new, LootContextParamSets.BLOCK));
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();

        event.createBlockAndItemTags(AnimusBlockTagsProvider::new, AnimusItemTagsProvider::new);

        var langCache = new LanguageProviderCache("en_us");
        var researchCache = new ResearchCache();

        generator.addProvider(true, NeoBookProvider.of(event, langCache, researchCache,
                new AnimusBookProvider()
        ));
        generator.addProvider(true, new AnimusLanguageProvider(output, langCache));
    }
}
