package com.breakinblocks.animusnv.compat.occultism;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.rituals.RitualAreaDescriptors;
import com.breakinblocks.neovitae.api.NeoVitaeAPI;
import com.breakinblocks.neovitae.api.spiritus.ISpiritusHandler;
import com.breakinblocks.neovitae.ritual.EnumRuneType;
import com.breakinblocks.neovitae.ritual.IMasterRitualStone;
import com.breakinblocks.neovitae.ritual.Ritual;
import com.breakinblocks.neovitae.ritual.RitualComponent;
import com.klikli_dev.occultism.common.entity.spirit.SpiritEntity;
import com.klikli_dev.occultism.common.item.spirit.BookOfCallingItem;
import com.klikli_dev.occultism.registry.OccultismItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class RitualSpiritBanishment extends Ritual {

    public static final String EFFECT_RANGE = "effect";
    private static final int DEFAULT_RADIUS = 5;
    private static final int MAX_RADIUS = 16;

    public RitualSpiritBanishment() {
        super(Constants.Rituals.SPIRIT_BANISHMENT, 0, 2000,
            "ritual." + Constants.Mod.MODID + "." + Constants.Rituals.SPIRIT_BANISHMENT);
        addBlockRange(EFFECT_RANGE, RitualAreaDescriptors.symmetricCube(DEFAULT_RADIUS));
        setMaximumVolumeAndDistanceOfRange(EFFECT_RANGE,
            RitualAreaDescriptors.maximumVolume(MAX_RADIUS, MAX_RADIUS), MAX_RADIUS, MAX_RADIUS);
    }

    @Override
    public boolean canActivate(IMasterRitualStone mrs, Player player) {
        return !(mrs.getWorldObj() instanceof ServerLevel level) || !findSpirits(level, mrs, player.getUUID()).isEmpty();
    }

    @Override
    public void performRitual(IMasterRitualStone mrs) {
        if (!(mrs.getWorldObj() instanceof ServerLevel level)) {
            return;
        }
        List<SpiritEntity> spirits = findSpirits(level, mrs, mrs.getOwner());
        if (spirits.isEmpty()) {
            mrs.stopRitual(BreakType.DEACTIVATE);
            return;
        }
        for (SpiritEntity spirit : spirits) {
            if (banish(level, mrs.getMasterBlockPos(), spirit)) {
                return;
            }
        }
    }

    private List<SpiritEntity> findSpirits(ServerLevel level, IMasterRitualStone mrs, UUID owner) {
        BlockPos masterPos = mrs.getMasterBlockPos();
        return level.getEntitiesOfClass(SpiritEntity.class, getBlockRange(EFFECT_RANGE).getAABB(masterPos),
                spirit -> spirit.isAlive() && owner != null && spirit.getOwnerReference() != null && owner.equals(spirit.getOwnerReference().getUUID())
                    && SpiritTier.of(spirit.getType()) != null).stream()
            .sorted(Comparator.comparingDouble(spirit -> spirit.distanceToSqr(masterPos.getCenter())))
            .toList();
    }

    private static boolean banish(ServerLevel level, BlockPos masterPos, SpiritEntity spirit) {
        SpiritTier tier = SpiritTier.of(spirit.getType());
        double amount = tier.killSpiritus() * AnimusConfig.occultism.banishmentMultiplier.get();
        ISpiritusHandler handler = NeoVitaeAPI.getInstance().getSpiritusHandler();
        if (handler.getMaxSpiritus(level, masterPos, tier.spiritus)
            - handler.getCurrentSpiritus(level, masterPos, tier.spiritus) < amount) {
            return false;
        }
        handler.addSpiritus(level, masterPos, tier.spiritus, amount);

        for (int slot = 0; slot < spirit.inventory.size(); slot++) {
            ItemStack carried = ItemUtil.getStack(spirit.inventory, slot);
            if (!carried.isEmpty()) {
                spirit.spawnAtLocation(level, carried);
                spirit.inventory.set(slot, ItemResource.EMPTY, 0);
            }
        }
        if (level.getRandom().nextDouble() < AnimusConfig.occultism.banishmentEssenceChance.get()) {
            if (tier == SpiritTier.AFRIT) {
                spirit.spawnAtLocation(level, OccultismItems.AFRIT_ESSENCE.get());
            } else if (tier == SpiritTier.MARID) {
                spirit.spawnAtLocation(level, OccultismItems.MARID_ESSENCE.get());
            }
        }

        BookOfCallingItem.spiritDeathRegister.put(spirit.getUUID(), level.getGameTime());
        level.sendParticles(ParticleTypes.SOUL, spirit.getX(), spirit.getY() + 1, spirit.getZ(), 30, 0.4, 0.8, 0.4, 0.05);
        level.playSound(null, spirit.blockPosition(), SoundEvents.SOUL_ESCAPE.value(), SoundSource.BLOCKS, 1.0F, 1.0F);
        spirit.discard();
        return true;
    }

    @Override
    public int getRefreshCost() {
        return 0;
    }

    @Override
    public void gatherComponents(Consumer<RitualComponent> components) {
        addParallelRunes(components, 1, 0, EnumRuneType.AIR);
        addCornerRunes(components, 2, 0, EnumRuneType.TENEBRAE);
        addParallelRunes(components, 3, 0, EnumRuneType.TENEBRAE);
        addCornerRunes(components, 3, 0, EnumRuneType.AIR);
        addOffsetRunes(components, 1, 3, 0, EnumRuneType.EARTH);
        addCornerRunes(components, 3, 1, EnumRuneType.AIR);
    }

    @Override
    public Ritual getNewCopy() {
        return new RitualSpiritBanishment();
    }
}
