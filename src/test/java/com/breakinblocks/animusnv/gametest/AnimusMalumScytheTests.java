package com.breakinblocks.animusnv.gametest;

import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.registry.AnimusItems;
import com.breakinblocks.neovitae.common.datacomponent.SpiritusType;
import com.breakinblocks.neovitae.common.item.NVItems;
import com.breakinblocks.neovitae.common.item.soul.SentientScytheItem;
import com.breakinblocks.neovitae.spiritus.ISpiritusGem;
import com.sammy.malum.common.entity.scythe.ScytheBoomerangEntity;
import com.sammy.malum.registry.common.MalumDamageTypes;
import com.sammy.malum.registry.common.MalumTags;
import com.sammy.malum.registry.common.enchantment.EnchantmentKeys;
import com.sammy.malum.registry.common.item.MalumItems;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Constants.Mod.MODID)
@PrefixGameTestTemplate(false)
public class AnimusMalumScytheTests {
    private static final String TEMPLATE = "empty_5x5x7";

    @GameTest(template = TEMPLATE)
    public void scythe_base_damage_survives_spiritus_recalculation(GameTestHelper h) {
        ServerPlayer player = playerAt(h, new BlockPos(2, 2, 2));
        ItemStack runic = new ItemStack(AnimusItems.RUNIC_SENTIENT_SCYTHE.get());
        ItemStack hand = new ItemStack(AnimusItems.HAND_OF_DEATH.get());
        double base = mainHandDamage(runic);
        h.assertTrue(mainHandDamage(hand) == base + 14, "fresh Hand of Death grants its bonus");
        for (ItemStack stack : List.of(runic, hand)) {
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            ((SentientScytheItem) stack.getItem()).recalculatePowers(stack, h.getLevel(), player);
        }
        h.assertTrue(mainHandDamage(runic) == base, "unpowered runic scythe retains its base damage");
        h.assertTrue(mainHandDamage(hand) == base + 14, "unpowered Hand of Death retains its bonus");
        ItemStack gem = new ItemStack(NVItems.SPIRITUS_GEM_GRAND.get());
        ((ISpiritusGem) gem.getItem()).setSpiritus(SpiritusType.RAW, gem, 4000);
        player.getInventory().add(gem);
        for (ItemStack stack : List.of(runic, hand)) {
            player.setItemInHand(InteractionHand.MAIN_HAND, stack);
            ((SentientScytheItem) stack.getItem()).recalculatePowers(stack, h.getLevel(), player);
        }
        h.assertTrue(mainHandDamage(runic) > base, "spiritus adds damage to the base");
        h.assertTrue(mainHandDamage(hand) == mainHandDamage(runic) + 14, "spiritus preserves the Hand of Death bonus");
        h.succeed();
    }

    private static double mainHandDamage(ItemStack stack) {
        return stack.getAttributeModifiers().modifiers().stream()
                .filter(entry -> entry.slot() == EquipmentSlotGroup.MAINHAND && entry.attribute().equals(Attributes.ATTACK_DAMAGE))
                .mapToDouble(entry -> entry.modifier().amount()).sum();
    }

    @GameTest(template = TEMPLATE)
    public void malum_enchantments_accept_animus_scythes(GameTestHelper h) {
        var enchantments = h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        for (Item item : List.of(AnimusItems.RUNIC_SENTIENT_SCYTHE.get(), AnimusItems.HAND_OF_DEATH.get())) {
            ItemStack stack = new ItemStack(item);
            h.assertTrue(stack.supportsEnchantment(enchantments.getOrThrow(EnchantmentKeys.HAUNTED)), "supports Haunted");
            h.assertTrue(stack.supportsEnchantment(enchantments.getOrThrow(EnchantmentKeys.ANIMATED)), "supports Animated");
        }
        h.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void animus_scythes_are_malum_scythes(GameTestHelper h) {
        h.assertTrue(
                new ItemStack(AnimusItems.RUNIC_SENTIENT_SCYTHE.get()).is(MalumTags.ItemTags.SCYTHES),
                "runic sentient scythe is tagged malum:scythe");
        h.assertTrue(
                new ItemStack(AnimusItems.HAND_OF_DEATH.get()).is(MalumTags.ItemTags.SCYTHES),
                "hand of death is tagged malum:scythe");
        h.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void scythe_area_attack_deals_malum_sweep_damage(GameTestHelper h) throws Exception {
        ServerPlayer player = playerAt(h, new BlockPos(2, 2, 1));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(AnimusItems.HAND_OF_DEATH.get()));
        Zombie target = h.spawn(EntityType.ZOMBIE, new BlockPos(2, 2, 3));
        Zombie bystander = h.spawn(EntityType.ZOMBIE, new BlockPos(3, 2, 3));

        Method areaAttack = Arrays.stream(SentientScytheItem.class.getDeclaredMethods())
                .filter(m -> m.getName().equals("performAreaAttack"))
                .findFirst()
                .orElseThrow();
        areaAttack.setAccessible(true);
        Object[] args = areaAttack.getParameterCount() == 5
                ? new Object[] {player, target, SpiritusType.RAW, 0, 1.0D}
                : new Object[] {player, target, SpiritusType.RAW, 0};
        areaAttack.invoke(player.getMainHandItem().getItem(), args);

        DamageSource source = bystander.getLastDamageSource();
        h.assertTrue(source != null, "bystander was hit by the area attack");
        h.assertTrue(source.is(MalumDamageTypes.SCYTHE_SWEEP), "area attack uses malum:scythe_sweep, got " + source);
        h.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void scythe_vanilla_sweep_deals_malum_sweep_damage(GameTestHelper h) throws Exception {
        ServerPlayer player = playerAt(h, new BlockPos(2, 2, 1));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(AnimusItems.RUNIC_SENTIENT_SCYTHE.get()));
        player.setOnGround(true);
        Field strength = LivingEntity.class.getDeclaredField("attackStrengthTicker");
        strength.setAccessible(true);
        strength.setInt(player, 100);
        Zombie target = h.spawn(EntityType.ZOMBIE, new BlockPos(2, 2, 2));
        Zombie bystander = h.spawn(EntityType.ZOMBIE, new BlockPos(3, 2, 2));

        List<DamageSource> bystanderHits = new ArrayList<>();
        Consumer<LivingIncomingDamageEvent> listener = event -> {
            if (event.getEntity() == bystander) {
                bystanderHits.add(event.getSource());
            }
        };
        NeoForge.EVENT_BUS.addListener(listener);
        try {
            player.attack(target);
        } finally {
            NeoForge.EVENT_BUS.unregister(listener);
        }

        h.assertFalse(bystanderHits.isEmpty(), "bystander was caught in the sweep");
        for (DamageSource source : bystanderHits) {
            h.assertFalse(source.is(DamageTypes.PLAYER_ATTACK), "sweep hit used plain player_attack, which Pact of the Reaper punishes");
        }
        h.assertTrue(bystanderHits.stream().anyMatch(source -> source.is(MalumDamageTypes.SCYTHE_SWEEP)), "sweep hits use malum:scythe_sweep");
        h.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void rebound_throws_animus_scythe(GameTestHelper h) {
        ServerPlayer player = playerAt(h, new BlockPos(2, 2, 2));
        ItemStack scythe = enchanted(h, AnimusItems.RUNIC_SENTIENT_SCYTHE.get(), EnchantmentKeys.REBOUND);
        player.setItemInHand(InteractionHand.MAIN_HAND, scythe);

        InteractionResultHolder<ItemStack> result = scythe.use(h.getLevel(), player, InteractionHand.MAIN_HAND);

        List<ScytheBoomerangEntity> thrown = h.getLevel()
                .getEntitiesOfClass(
                        ScytheBoomerangEntity.class, player.getBoundingBox().inflate(6));
        thrown.forEach(ScytheBoomerangEntity::discard);
        h.assertTrue(result.getResult().consumesAction(), "right click is handled by rebound");
        h.assertFalse(thrown.isEmpty(), "rebound spawns a thrown scythe");
        h.assertTrue(
                player.getMainHandItem().is(MalumItems.SOUL_OF_A_SCYTHE.get()),
                "scythe leaves the hand while thrown");
        h.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void ascension_triggers_on_animus_scythe(GameTestHelper h) {
        ServerPlayer player = playerAt(h, new BlockPos(2, 2, 2));
        ItemStack scythe = enchanted(h, AnimusItems.HAND_OF_DEATH.get(), EnchantmentKeys.ASCENSION);
        player.setItemInHand(InteractionHand.MAIN_HAND, scythe);

        InteractionResultHolder<ItemStack> result = scythe.use(h.getLevel(), player, InteractionHand.MAIN_HAND);

        h.assertTrue(result.getResult().consumesAction(), "right click is handled by ascension");
        h.assertTrue(player.getCooldowns().isOnCooldown(scythe.getItem()), "ascension puts the scythe on cooldown");
        h.succeed();
    }

    private static ServerPlayer playerAt(GameTestHelper h, BlockPos relative) {
        ServerPlayer player = RegressionTestSupport.player(h.getLevel());
        BlockPos pos = h.absolutePos(relative);
        player.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0f, 0.0f);
        return player;
    }

    private static ItemStack enchanted(GameTestHelper h, Item item, ResourceKey<Enchantment> key) {
        ItemStack stack = new ItemStack(item);
        stack.enchant(
                h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key), 1);
        return stack;
    }
}
