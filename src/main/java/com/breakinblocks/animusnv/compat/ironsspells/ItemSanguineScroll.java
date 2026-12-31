package com.breakinblocks.animusnv.compat.ironsspells;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.registry.AnimusDataComponents;
import com.breakinblocks.animusnv.util.AnimusRitualHelper;
import io.redspace.ironsspellbooks.registries.SpellRegistry;
import io.redspace.ironsspellbooks.spells.AbstractSpell;
import io.redspace.ironsspellbooks.spells.SpellcastingComponentTypes;
import io.redspace.ironsspellbooks.util.MinecraftInstanceHelper;
import io.redspace.skillcasting.cast.CastSource;
import io.redspace.skillcasting.cast.CasterRef;
import io.redspace.skillcasting.cast.SkillcastingData;
import io.redspace.skillcasting.cast.SkillcastingManager;
import io.redspace.skillcasting.registry.SkillRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import com.breakinblocks.neovitae.api.soul.IAnima;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;

import java.util.List;

/**
 * Sanguine Scroll - Reusable spell scroll that consumes EV instead of being consumed
 *
 * Features:
 * - Stores a single spell with level
 * - Consumes EV to cast (mana cost × 150)
 * - Has durability based on slate tier
 * - Created by infusing normal scrolls at Ara Vitae
 */
public class ItemSanguineScroll extends Item {

    public enum SlateType {
        RASA(50),
        ROBUR(100),
        ANIMATA(200),
        SPIRITUS(400),
        AETHEREA(600);

        private final int durability;

        SlateType(int durability) {
            this.durability = durability;
        }

        public int getDurability() {
            return durability;
        }
    }

    public static final String CAST_SOURCE = Constants.Mod.MODID + ":sanguine_scroll";

    private final SlateType slateType;

    public ItemSanguineScroll(SlateType slateType) {
        super(new Properties()
            .stacksTo(1)
            .durability(slateType.getDurability()));
        this.slateType = slateType;
    }

    public SlateType getSlateType() {
        return slateType;
    }

    public static void setSpell(ItemStack stack, String spellId, int spellLevel) {
        stack.set(AnimusDataComponents.SPELL_ID.get(), spellId);
        stack.set(AnimusDataComponents.SPELL_LEVEL.get(), spellLevel);
    }

    public static String getSpellId(ItemStack stack) {
        return stack.getOrDefault(AnimusDataComponents.SPELL_ID.get(), "");
    }

    public static int getSpellLevel(ItemStack stack) {
        return stack.getOrDefault(AnimusDataComponents.SPELL_LEVEL.get(), 0);
    }

    private static AbstractSpell getSpell(String spellId) {
        ResourceLocation id = ResourceLocation.tryParse(spellId);
        return id == null ? null : SpellRegistry.getSpell(id);
    }

    public static int getEVCost(Player player, AbstractSpell spell, int spellLevel) {
        int manaCost = SkillcastingManager.buildCastContext(CasterRef.entity(player), SkillRegistry.holder(spell),
            spellLevel, CastSource.of(CAST_SOURCE, "")).getOrDefault(SpellcastingComponentTypes.MANA_COST, 0);
        int evPerMana = AnimusConfig.ironsSpells.evPerMana.get();
        double multiplier = AnimusConfig.ironsSpells.sanguineScrollEVMultiplier.get();
        return (int) Math.min(Integer.MAX_VALUE, Math.ceil((double) manaCost * evPerMana * multiplier));
    }

    public static boolean hasSpell(ItemStack stack) {
        String spellId = getSpellId(stack);
        return spellId != null && !spellId.isEmpty();
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);

        if (level.isClientSide) {
            return InteractionResultHolder.pass(stack);
        }

        if (!hasSpell(stack)) {
            player.displayClientMessage(
                Component.literal("Empty Sanguine Scroll - Use at Ara Vitae to infuse with a spell")
                    .withStyle(ChatFormatting.GRAY),
                true
            );
            return InteractionResultHolder.fail(stack);
        }

        String spellId = getSpellId(stack);
        int spellLevel = getSpellLevel(stack);

        AbstractSpell spell = getSpell(spellId);
        if (spell == null) {
            player.displayClientMessage(
                Component.literal("Invalid spell data")
                    .withStyle(ChatFormatting.RED),
                true
            );
            return InteractionResultHolder.fail(stack);
        }

        if (SkillcastingData.get(player).cooldowns().isOnCooldown(spell)) {
            player.displayClientMessage(
                Component.literal("Spell is on cooldown")
                    .withStyle(ChatFormatting.GOLD),
                true
            );
            return InteractionResultHolder.fail(stack);
        }

        int evCost = getEVCost(player, spell, spellLevel);

        IAnima network = AnimusRitualHelper.getNetworkForBoundItem(player, stack);
        if (network == null || network.getCurrentEV() < evCost) {
            player.displayClientMessage(
                Component.literal("Not enough EV! Need " + evCost + " EV")
                    .withStyle(ChatFormatting.RED),
                true
            );
            return InteractionResultHolder.fail(stack);
        }

        int reserved = network.syphon(AnimaTicket.create(evCost));
        boolean accepted = false;
        EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        try {
            if (reserved != evCost) return InteractionResultHolder.fail(stack);
            accepted = SkillcastingManager.attemptInitiateCast(CasterRef.entity(player), SkillRegistry.holder(spell),
                spellLevel, CastSource.of(CAST_SOURCE, slot));
            if (!accepted) return InteractionResultHolder.fail(stack);

            if (level instanceof ServerLevel serverLevel) {
                stack.hurtAndBreak(1, serverLevel, player, (item) ->
                    player.onEquippedItemBroken(item, slot));
            }

            level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.BOOK_PAGE_TURN,
                SoundSource.PLAYERS,
                1.0F,
                1.2F
            );

            return InteractionResultHolder.consume(stack);

        } catch (Exception e) {
            player.displayClientMessage(
                Component.literal("Failed to cast spell: " + e.getMessage())
                    .withStyle(ChatFormatting.RED),
                true
            );
            return InteractionResultHolder.fail(stack);
        } finally {
            if (!accepted && reserved > 0) network.add(AnimaTicket.create(reserved), Integer.MAX_VALUE);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);

        tooltip.add(Component.literal("Reusable spell scroll")
            .withStyle(ChatFormatting.DARK_RED));

        tooltip.add(Component.literal(""));

        if (hasSpell(stack)) {
            String spellId = getSpellId(stack);
            int spellLevel = getSpellLevel(stack);

            AbstractSpell spell = getSpell(spellId);
            if (spell != null) {
                tooltip.add(Component.literal("Spell: ")
                    .withStyle(ChatFormatting.GOLD)
                    .append(Component.literal(spell.getDisplayName(null).getString())
                        .withStyle(ChatFormatting.WHITE)));

                tooltip.add(Component.literal("Level: " + spellLevel)
                    .withStyle(ChatFormatting.GRAY));

                Player player = MinecraftInstanceHelper.getPlayer();
                if (player != null) {
                    tooltip.add(Component.literal(""));
                    tooltip.add(Component.literal("Cost: " + getEVCost(player, spell, spellLevel) + " EV")
                        .withStyle(ChatFormatting.RED));
                }

                int damage = stack.getDamageValue();
                int maxDamage = stack.getMaxDamage();
                int usesRemaining = maxDamage - damage;

                tooltip.add(Component.literal("Uses: " + usesRemaining + "/" + maxDamage)
                    .withStyle(ChatFormatting.YELLOW));
            } else {
                tooltip.add(Component.literal("Invalid spell data")
                    .withStyle(ChatFormatting.RED));
            }
        } else {
            tooltip.add(Component.literal("Empty - Infuse at Ara Vitae")
                .withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        }

        tooltip.add(Component.literal(""));
        tooltip.add(Component.literal("Slate: " + slateType.name())
            .withStyle(ChatFormatting.DARK_GRAY));

        tooltip.add(Component.literal(""));
        tooltip.add(Component.literal("Right-click to cast spell")
            .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return false;
    }

    @Override
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return false;
    }
}
