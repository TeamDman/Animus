package com.breakinblocks.animusnv.items;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.entities.EntitySentientArrow;
import com.breakinblocks.animusnv.util.SpiritusTypeHelper;
import com.breakinblocks.animusnv.util.SpiritusWeaponStats;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.*;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import com.breakinblocks.animusnv.util.HellforgedGear;
import com.breakinblocks.neovitae.common.datacomponent.SpiritusType;
import com.breakinblocks.neovitae.common.item.soul.HellforgedHelper;
import com.breakinblocks.neovitae.common.item.soul.SpiritusTooltipHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * Sentient Bow - A demon-will powered bow
 * Consumes 1 will per shot instead of arrows
 * Attunes to the Spiritus type in the player's gems
 * Fires spectral-like arrows that vanish after impact
 * Drops Spiritus matching the bow's attuned type on kill
 */
public class ItemSentientBow extends BowItem {
    // Damage scaling by will type (base arrow damage is 2, these are bonus)
    public static final double[] defaultDamageAdded = new double[]{1.0, 2.0, 3.0, 4.0, 5.0};
    public static final double[] corrosiveDamageAdded = new double[]{1.5, 2.5, 3.5, 5.0, 6.0};
    public static final double[] destructiveDamageAdded = new double[]{2.0, 3.5, 5.0, 7.0, 9.0};
    public static final double[] vengefulDamageAdded = new double[]{1.0, 1.5, 2.5, 3.5, 4.5};
    public static final double[] steadfastDamageAdded = new double[]{0.5, 1.0, 2.0, 3.0, 4.0};

    // Effect durations (in ticks) - poisonTime differs from spear, so kept here
    public static final int[] poisonTime = new int[]{40, 60, 100, 140, 200};
    public static final int[] slowTime = new int[]{60, 100, 140, 180, 240};
    public static final int[] slowLevel = new int[]{0, 1, 1, 2, 2};

    // Default will cost per shot (used before config loads)
    public static final double DEFAULT_SPIRITUS_COST = 1.0;

    private static final double BASE_ARROW_DAMAGE = 2.0;

    public static double getSpiritusCostPerShot() {
        try {
            return AnimusConfig.weapons.sentientBowSpiritusCost.get();
        } catch (IllegalStateException e) {
            return DEFAULT_SPIRITUS_COST;
        }
    }

    public static double getSpiritusCostPerShot(ItemStack stack) {
        return getSpiritusCostPerShot() * HellforgedHelper.drainMultiplier(stack);
    }

    public ItemSentientBow(Item.Properties props) {
        super(props
            .stacksTo(1)
            .durability(500)
            .enchantable(1)
            .rarity(Rarity.RARE));
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        tooltip.accept(Component.translatable(Constants.Localizations.Tooltips.SENTIENT_BOW_FLAVOUR)
            .withStyle(ChatFormatting.ITALIC, ChatFormatting.GRAY));

        SpiritusTooltipHelper.appendSpiritusInfo(stack, "sentientBow", tooltip, flag);
        HellforgedGear.appendWeaponPerks(stack, tooltip, "tooltip.animusnv.hellforged.straight_arrows");

        if (flag.hasShiftDown()) {
            tooltip.accept(Component.translatable(Constants.Localizations.Tooltips.SENTIENT_BOW_INFO)
                .withStyle(ChatFormatting.GRAY));
            tooltip.accept(Component.translatable(Constants.Localizations.Tooltips.SENTIENT_BOW_SPIRITUS_DROPS)
                .withStyle(ChatFormatting.YELLOW));
        }
    }

    public static int getLevel(ItemStack stack, double soulsRemaining) {
        return SpiritusWeaponStats.getLevel(soulsRemaining);
    }

    public static double getDamageAdded(SpiritusType type, int level) {
        level = Math.min(level, 4);
        return switch (type) {
            case RUINA -> corrosiveDamageAdded[level];
            case NIHILUM -> destructiveDamageAdded[level];
            case VINDICTA -> vengefulDamageAdded[level];
            case INVICTUS -> steadfastDamageAdded[level];
            default -> defaultDamageAdded[level];
        };
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        SpiritusType type = getCurrentType(stack);
        double soulsRemaining = getTotalSpiritusOfType(player, type);
        if (!player.getAbilities().instabuild && soulsRemaining < getSpiritusCostPerShot(stack)) {
            if (!level.isClientSide()) {
                player.sendOverlayMessage(
                    Component.translatable("text.component.animusnv.sentient_bow.no_spiritus")
                        .withStyle(ChatFormatting.RED));
            }
            return InteractionResult.FAIL;
        }

        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player)) {
            return false;
        }

        SpiritusType type = getCurrentType(stack);
        double soulsRemaining = getTotalSpiritusOfType(player, type);

        if (soulsRemaining < getSpiritusCostPerShot(stack)) {
            if (!level.isClientSide()) {
                player.sendOverlayMessage(
                    Component.translatable("text.component.animusnv.sentient_bow.no_spiritus")
                        .withStyle(ChatFormatting.RED));
            }
            return false;
        }

        int useDuration = this.getUseDuration(stack, entity) - timeLeft;
        float power = getPowerForTime(useDuration);

        if (power < 0.1F) {
            return false;
        }

        if (!level.isClientSide() && level instanceof ServerLevel serverLevel) {
            drainSpiritusFromPlayer(player, type, getSpiritusCostPerShot(stack));

            int spiritusLevel = getLevel(stack, soulsRemaining);
            double bonusDamage = getDamageAdded(type, spiritusLevel);

            EntitySentientArrow arrow = new EntitySentientArrow(level, player);
            arrow.setSpiritusType(type);
            arrow.setSpiritusLevel(spiritusLevel);
            arrow.setBonusDamage(bonusDamage);
            arrow.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, power * 3.0F, 1.0F);

            int powerEnchant = stack.getEnchantmentLevel(serverLevel.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.POWER));
            if (powerEnchant > 0) {
                arrow.setBaseDamage(BASE_ARROW_DAMAGE + (double) powerEnchant * 0.5D + 0.5D);
            }

            int flameEnchant = stack.getEnchantmentLevel(serverLevel.registryAccess()
                .lookupOrThrow(Registries.ENCHANTMENT)
                .getOrThrow(Enchantments.FLAME));
            if (flameEnchant > 0) {
                arrow.setRemainingFireTicks(100);
            }

            if (HellforgedHelper.isHellforged(stack)) {
                double multiplier = HellforgedGear.damageMultiplier(stack);
                arrow.setBaseDamage(arrow.getBaseDamage() * multiplier);
                arrow.setBonusDamage(bonusDamage * multiplier);
                arrow.setNoGravity(true);
            }

            if (power >= 1.0F) {
                arrow.setCritArrow(true);
            }

            arrow.pickup = AbstractArrow.Pickup.DISALLOWED;

            level.addFreshEntity(arrow);
            level.playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 1.0F,
                1.0F / (level.getRandom().nextFloat() * 0.4F + 1.2F) + power * 0.5F);

            stack.hurtAndBreak(1, serverLevel, player, (item) -> {});
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        return true;
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return (stack) -> false;
    }

    @Override
    public int getDefaultProjectileRange() {
        return 15;
    }

    public SpiritusType getCurrentType(ItemStack stack) {
        return SpiritusTypeHelper.getCurrentType(stack);
    }

    public void setCurrentType(ItemStack stack, SpiritusType type) {
        SpiritusTypeHelper.setCurrentType(stack, type);
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);

        if (entity instanceof Player player) {
            SpiritusType newType = SpiritusTypeHelper.findSpiritusType(player);
            if (newType != getCurrentType(stack)) {
                setCurrentType(stack, newType);
            }
        }
    }

    private static double getTotalSpiritusOfType(Player player, SpiritusType type) {
        return SpiritusTypeHelper.getTotalSpiritusOfType(player, type);
    }

    private static void drainSpiritusFromPlayer(Player player, SpiritusType type, double amount) {
        SpiritusTypeHelper.drainSpiritusFromPlayer(player, type, amount);
    }

    public List<ItemStack> getRandomSpiritusDrop(LivingEntity killedEntity, LivingEntity attackingEntity,
                                                   ItemStack stack, int looting) {
        return new ArrayList<>();
    }

    @Override
    public boolean isFoil(ItemStack stack) {
        return super.isFoil(stack) || getCurrentType(stack) != SpiritusType.RAW;
    }
}
