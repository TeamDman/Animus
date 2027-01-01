package com.breakinblocks.animusnv.compat.occultism;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.neovitae.common.datamap.EntitySacrificeHelper;
import com.klikli_dev.occultism.common.blockentity.GoldenSacrificialBowlBlockEntity;
import com.klikli_dev.occultism.crafting.recipe.RitualRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.DefaultAttributes;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public final class PentacleHelper {

    public static final TagKey<EntityType<?>> COSTLY_SACRIFICES = TagKey.create(Registries.ENTITY_TYPE,
        Identifier.fromNamespaceAndPath(Constants.Mod.MODID, "costly_sacrifices"));

    private PentacleHelper() {}

    public static <T extends BlockEntity> List<T> findBlockEntities(ServerLevel level, AABB area, Class<T> type) {
        List<T> found = new ArrayList<>();
        for (int x = SectionPos.blockToSectionCoord(area.minX); x <= SectionPos.blockToSectionCoord(area.maxX); x++) {
            for (int z = SectionPos.blockToSectionCoord(area.minZ); z <= SectionPos.blockToSectionCoord(area.maxZ); z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (type.isInstance(blockEntity) && area.contains(blockEntity.getBlockPos().getCenter())) {
                        found.add(type.cast(blockEntity));
                    }
                }
            }
        }
        return found;
    }

    public static List<GoldenSacrificialBowlBlockEntity> findWaitingBowls(ServerLevel level, AABB area, BlockPos center) {
        return findBlockEntities(level, area, GoldenSacrificialBowlBlockEntity.class).stream()
            .filter(PentacleHelper::isWaiting)
            .sorted(Comparator.comparingDouble(bowl -> bowl.getBlockPos().distSqr(center)))
            .toList();
    }

    public static boolean isWaiting(GoldenSacrificialBowlBlockEntity bowl) {
        return bowl.getCurrentRitualRecipe() != null
            && bowl.getCurrentRitualRecipe().value().requiresSacrifice()
            && !bowl.sacrificeFulfilled();
    }

    public static Optional<Substitute> findSubstitute(RitualRecipe recipe) {
        return BuiltInRegistries.ENTITY_TYPE.get(recipe.getEntityToSacrifice()).stream()
            .flatMap(tag -> tag.stream())
            .map(Holder::value)
            .map(type -> new Substitute(type, price(type)))
            .min(Comparator.comparingInt(Substitute::price));
    }

    public static int price(EntityType<?> type) {
        if (type.builtInRegistryHolder().is(COSTLY_SACRIFICES)) {
            return AnimusConfig.occultism.substituteCostlyPrice.get();
        }
        double price = maxHealth(type) * EntitySacrificeHelper.getSacrificeValue(type).evPerDamage()
            * AnimusConfig.occultism.substituteMultiplier.get();
        int min = AnimusConfig.occultism.substituteMinPrice.get();
        return (int) Mth.clamp(price, min, Math.max(min, AnimusConfig.occultism.substituteMaxPrice.get()));
    }

    @SuppressWarnings("unchecked")
    private static double maxHealth(EntityType<?> type) {
        return DefaultAttributes.hasSupplier(type)
            ? DefaultAttributes.getSupplier((EntityType<? extends LivingEntity>) type).getValue(Attributes.MAX_HEALTH)
            : 20;
    }

    public record Substitute(EntityType<?> type, int price) {}
}
