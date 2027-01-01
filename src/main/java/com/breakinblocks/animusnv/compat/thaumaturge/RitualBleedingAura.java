package com.breakinblocks.animusnv.compat.thaumaturge;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.neovitae.api.NeoVitaeAPI;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.soul.IAnima;
import com.breakinblocks.neovitae.ritual.EnumRuneType;
import com.breakinblocks.neovitae.ritual.IMasterRitualStone;
import com.breakinblocks.neovitae.ritual.Ritual;
import com.breakinblocks.neovitae.ritual.RitualComponent;
import com.leclowndu93150.thaumaturge.api.aura.AuraHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;

import java.util.function.Consumer;

public class RitualBleedingAura extends Ritual {

    public RitualBleedingAura() {
        super(Constants.Rituals.BLEEDING_AURA, 0, 5000,
            "ritual." + Constants.Mod.MODID + "." + Constants.Rituals.BLEEDING_AURA);
    }

    @Override
    public void performRitual(IMasterRitualStone mrs) {
        if (!(mrs.getWorldObj() instanceof ServerLevel level)) {
            return;
        }
        BlockPos masterPos = mrs.getMasterBlockPos();
        float room = AuraHelper.getAuraBase(level, masterPos) - AuraHelper.getTotalAura(level, masterPos);
        float vis = (float) Math.min(room, AnimusConfig.thaumaturge.bleedingAuraVisPerCycle.get());
        if (vis <= 0) {
            return;
        }

        IAnima anima = NeoVitaeAPI.getInstance().getAnima(mrs.getOwner());
        int cost = (int) Math.ceil(vis * AnimusConfig.thaumaturge.bleedingAuraEvPerVis.get());
        if (anima == null || anima.getCurrentEV() < cost) {
            return;
        }
        if (cost > 0) {
            anima.syphon(AnimaTicket.create(cost));
        }

        AuraHelper.addVis(level, masterPos, vis);
        float flux = (float) (vis * AnimusConfig.thaumaturge.bleedingAuraFluxPerVis.get());
        if (flux > 0) {
            AuraHelper.addFlux(level, masterPos, flux);
        }
        level.sendParticles(ParticleTypes.CRIMSON_SPORE, masterPos.getX() + 0.5, masterPos.getY() + 1.2,
            masterPos.getZ() + 0.5, 12, 1.0, 0.5, 1.0, 0.01);
    }

    @Override
    public int getRefreshCost() {
        return 0;
    }

    @Override
    public void gatherComponents(Consumer<RitualComponent> components) {
        addParallelRunes(components, 1, 0, EnumRuneType.WATER);
        addCornerRunes(components, 2, 0, EnumRuneType.AIR);
        addParallelRunes(components, 3, 0, EnumRuneType.FIRE);
        addCornerRunes(components, 2, 1, EnumRuneType.WATER);
        addParallelRunes(components, 3, 1, EnumRuneType.EARTH);
    }

    @Override
    public Ritual getNewCopy() {
        return new RitualBleedingAura();
    }
}
