package com.breakinblocks.animusnv.compat.occultism;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.neovitae.common.item.soul.ISentientTool;
import com.breakinblocks.neovitae.common.item.soul.SentientToolHelper;
import com.breakinblocks.neovitae.spiritus.PlayerSpiritusHandler;
import com.klikli_dev.occultism.common.blockentity.GoldenSacrificialBowlBlockEntity;
import com.klikli_dev.occultism.common.ritual.Ritual;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

public class OccultismHandler {

    public static final TagKey<DamageType> PENTACLE_SACRIFICE = TagKey.create(Registries.DAMAGE_TYPE,
        Identifier.fromNamespaceAndPath(Constants.Mod.MODID, "pentacle_sacrifice"));

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onDeath(LivingDeathEvent event) {
        LivingEntity victim = event.getEntity();
        if (!(victim.level() instanceof ServerLevel level)) {
            return;
        }
        if (event.getSource().getEntity() instanceof Player player) {
            releaseSpiritus(level, player, victim);
        } else if (event.getSource().is(PENTACLE_SACRIFICE) && AnimusConfig.occultism.ritualsFeedPentacles.get()) {
            feedPentacle(level, victim);
        }
    }

    private static void feedPentacle(ServerLevel level, LivingEntity victim) {
        AABB area = new AABB(victim.position(), victim.position()).inflate(Ritual.SACRIFICE_DETECTION_RANGE + 1);
        for (GoldenSacrificialBowlBlockEntity bowl : PentacleHelper.findWaitingBowls(level, area, victim.blockPosition())) {
            if (bowl.getBlockPos().getCenter().distanceToSqr(victim.position()) <= Ritual.SACRIFICE_DETECTION_RANGE_SQUARE
                && bowl.getCurrentRitualRecipe().value().getRitual().isValidSacrifice(victim)) {
                bowl.notifySacrifice(victim);
                return;
            }
        }
    }

    private static void releaseSpiritus(ServerLevel level, Player player, LivingEntity victim) {
        SpiritTier tier = SpiritTier.of(victim.getType());
        if (tier == null || !(player.getMainHandItem().getItem() instanceof ISentientTool)) {
            return;
        }
        double amount = tier.killSpiritus();
        double left = amount - PlayerSpiritusHandler.addSpiritus(tier.spiritus, player, amount);
        if (left > 0) {
            victim.spawnAtLocation(level, SentientToolHelper.getSoulItemForType(tier.spiritus).createSpiritus(left));
        }
    }
}
