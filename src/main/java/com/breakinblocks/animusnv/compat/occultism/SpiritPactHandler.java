package com.breakinblocks.animusnv.compat.occultism;

import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.compat.SentientUpgradeHelper;
import com.klikli_dev.occultism.common.entity.familiar.IFamiliar;
import com.klikli_dev.occultism.common.item.familiar.FamiliarCurio;
import com.klikli_dev.occultism.registry.OccultismEffects;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.items.IItemHandler;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.ArrayList;
import java.util.List;

public class SpiritPactHandler {

    public static final Identifier SPIRIT_PACT =
        Identifier.fromNamespaceAndPath(Constants.Mod.MODID, "spirit_pact");
    public static final int MAX_LEVEL = 3;
    private static final int THIRD_EYE_LEVEL = 2;
    private static final int INTERVAL = 20;
    private static final int THIRD_EYE_DURATION = 60;
    private static final double FAMILIAR_RANGE = 8;
    private static final float EXPERIENCE = 1.0F;

    @SubscribeEvent
    public void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof ServerPlayer player && !player.isSpectator()
            && player.tickCount % INTERVAL == 0) {
            refresh(player);
        }
    }

    public void refresh(ServerPlayer player) {
        if (!SentientUpgradeHelper.hasFullSet(player)) {
            return;
        }
        List<IFamiliar> familiars = activeFamiliars(player);
        if (familiars.isEmpty()) {
            return;
        }
        SentientUpgradeHelper.addExperience(player, SPIRIT_PACT, EXPERIENCE);

        int level = Math.min(SentientUpgradeHelper.getUpgradeLevel(player, SPIRIT_PACT), MAX_LEVEL);
        if (level <= 0) {
            return;
        }
        int bonus = level == MAX_LEVEL ? 2 : 1;
        for (IFamiliar familiar : familiars) {
            for (MobEffectInstance effect : familiar.getFamiliarEffects()) {
                player.addEffect(new MobEffectInstance(effect.getEffect(), effect.getDuration(),
                    effect.getAmplifier() + bonus, effect.isAmbient(), effect.isVisible(), effect.showIcon()));
            }
        }
        if (level >= THIRD_EYE_LEVEL) {
            player.addEffect(new MobEffectInstance(OccultismEffects.THIRD_EYE, THIRD_EYE_DURATION, 0, false, false, true));
        }
    }

    public static List<IFamiliar> activeFamiliars(ServerPlayer player) {
        List<IFamiliar> familiars = new ArrayList<>();
        for (Mob mob : player.level().getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(FAMILIAR_RANGE),
            mob -> mob instanceof IFamiliar && mob.isAlive() && mob.distanceTo(player) < FAMILIAR_RANGE)) {
            addIfActive(familiars, (IFamiliar) mob, player);
        }
        CuriosApi.getCuriosInventory(player).ifPresent(curios -> {
            IItemHandler equipped = curios.getEquippedCurios();
            for (int slot = 0; slot < equipped.getSlots(); slot++) {
                ItemStack stack = equipped.getStackInSlot(slot);
                if (stack.getItem() instanceof FamiliarCurio) {
                    FamiliarCurio.getFamiliar(stack, player.level())
                        .forEach(familiar -> addIfActive(familiars, familiar, player));
                }
            }
        });
        return familiars;
    }

    private static void addIfActive(List<IFamiliar> familiars, IFamiliar familiar, ServerPlayer player) {
        if (familiar != null && familiar.getFamiliarOwner() == player && familiar.isAbilityEnabled(player)) {
            familiars.add(familiar);
        }
    }
}
