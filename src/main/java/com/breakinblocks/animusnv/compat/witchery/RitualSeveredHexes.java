package com.breakinblocks.animusnv.compat.witchery;

import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.rituals.RitualAreaDescriptors;
import com.breakinblocks.neovitae.ritual.EnumRuneType;
import com.breakinblocks.neovitae.ritual.IMasterRitualStone;
import com.breakinblocks.neovitae.ritual.Ritual;
import com.breakinblocks.neovitae.ritual.RitualComponent;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

import java.util.List;
import java.util.function.Consumer;

public class RitualSeveredHexes extends Ritual {
    public static final String EFFECT_RANGE = "effect";
    private static final int DEFAULT_RADIUS = 5;
    private static final int MAX_RADIUS = 10;

    public RitualSeveredHexes() {
        super(Constants.Rituals.SEVERED_HEXES, 0, 10000, "ritual." + Constants.Mod.MODID + "." + Constants.Rituals.SEVERED_HEXES);
        addBlockRange(EFFECT_RANGE, RitualAreaDescriptors.symmetricCube(DEFAULT_RADIUS));
        setMaximumVolumeAndDistanceOfRange(EFFECT_RANGE,
            RitualAreaDescriptors.maximumVolume(MAX_RADIUS, MAX_RADIUS), MAX_RADIUS, MAX_RADIUS);
    }

    @Override
    public boolean canActivate(IMasterRitualStone mrs, Player player) {
        return mrs.getWorldObj().isClientSide() || !findCursedPlayers(mrs).isEmpty();
    }

    @Override
    public void performRitual(IMasterRitualStone mrs) {
        if (!(mrs.getWorldObj() instanceof ServerLevel level)) {
            return;
        }

        List<Player> cursed = findCursedPlayers(mrs);
        if (cursed.isEmpty()) {
            return;
        }

        for (Player player : cursed) {
            int severed = WitcheryBridge.removeAllCurses(player);
            player.displayClientMessage(Component.translatable("ritual.animusnv.ritual_severed_hexes.success", severed)
                .withStyle(ChatFormatting.LIGHT_PURPLE), true);
            level.sendParticles(ParticleTypes.ENCHANTED_HIT, player.getX(), player.getY() + 1.0, player.getZ(),
                30, 0.4, 0.8, 0.4, 0.2);
            level.playSound(null, player.blockPosition(), SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1.0F, 0.6F);
        }

        mrs.stopRitual(BreakType.DEACTIVATE);
    }

    private List<Player> findCursedPlayers(IMasterRitualStone mrs) {
        BlockPos masterPos = mrs.getMasterBlockPos();
        return mrs.getWorldObj().getEntitiesOfClass(Player.class, getBlockRange(EFFECT_RANGE).getAABB(masterPos),
            player -> player.isAlive() && WitcheryBridge.isCursed(player));
    }

    @Override
    public int getRefreshCost() {
        return 0;
    }

    @Override
    public void gatherComponents(Consumer<RitualComponent> components) {
        addParallelRunes(components, 1, 0, EnumRuneType.TENEBRAE);
        addCornerRunes(components, 2, 0, EnumRuneType.FIRE);
        addParallelRunes(components, 3, 0, EnumRuneType.AIR);
        addCornerRunes(components, 3, 0, EnumRuneType.TENEBRAE);
        addOffsetRunes(components, 1, 3, 0, EnumRuneType.WATER);
        addCornerRunes(components, 3, 1, EnumRuneType.TENEBRAE);
        addCornerRunes(components, 3, 2, EnumRuneType.AIR);
    }

    @Override
    public Ritual getNewCopy() {
        return new RitualSeveredHexes();
    }
}
