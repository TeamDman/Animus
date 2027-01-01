package com.breakinblocks.animusnv.compat.occultism;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.neovitae.common.datacomponent.SpiritusType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

import javax.annotation.Nullable;

public enum SpiritTier {
    FOLIOT("foliot", SpiritusType.RAW),
    DJINNI("djinni", SpiritusType.INVICTUS),
    AFRIT("afrit", SpiritusType.NIHILUM),
    MARID("marid", SpiritusType.VINDICTA),
    WILD("wild", SpiritusType.RUINA);

    public final TagKey<EntityType<?>> tag;
    public final SpiritusType spiritus;

    SpiritTier(String name, SpiritusType spiritus) {
        this.tag = TagKey.create(Registries.ENTITY_TYPE,
            Identifier.fromNamespaceAndPath(Constants.Mod.MODID, "occultism_spirits/" + name));
        this.spiritus = spiritus;
    }

    public double killSpiritus() {
        return AnimusConfig.occultism.spiritusPerKill.get(this.ordinal()).get();
    }

    @Nullable
    public static SpiritTier of(EntityType<?> type) {
        for (SpiritTier tier : values()) {
            if (type.builtInRegistryHolder().is(tier.tag)) {
                return tier;
            }
        }
        return null;
    }
}
