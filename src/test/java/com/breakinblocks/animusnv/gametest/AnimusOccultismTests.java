package com.breakinblocks.animusnv.gametest;

import com.breakinblocks.animusnv.AnimusConfig;
import com.breakinblocks.animusnv.Constants;
import com.breakinblocks.animusnv.compat.OccultismCompat;
import com.breakinblocks.animusnv.compat.SentientUpgradeHelper;
import com.breakinblocks.animusnv.compat.occultism.AltarTormentorJob;
import com.breakinblocks.animusnv.compat.occultism.ForgeGathererJob;
import com.breakinblocks.animusnv.compat.occultism.PentacleCost;
import com.breakinblocks.animusnv.compat.occultism.PentacleHelper;
import com.breakinblocks.animusnv.compat.occultism.SpiritPactHandler;
import com.breakinblocks.animusnv.compat.occultism.SpiritTier;
import com.breakinblocks.animusnv.compat.occultism.ThirdEyeSigilEffect;
import com.breakinblocks.neovitae.api.NeoVitaeAPI;
import com.breakinblocks.neovitae.api.soul.AnimaTicket;
import com.breakinblocks.neovitae.api.soul.IAnima;
import com.breakinblocks.neovitae.common.block.BlockRitualStone;
import com.breakinblocks.neovitae.common.blockentity.AraVitaeTile;
import com.breakinblocks.neovitae.common.blockentity.HellfireForgeBlockEntity;
import com.breakinblocks.neovitae.common.blockentity.MasterRitualStoneBlockEntity;
import com.breakinblocks.neovitae.common.damagesource.NVDamageSources;
import com.breakinblocks.neovitae.common.datacomponent.Binding;
import com.breakinblocks.neovitae.common.datacomponent.NVDataComponents;
import com.breakinblocks.neovitae.common.datacomponent.SpiritusType;
import com.breakinblocks.neovitae.common.datamap.EntitySacrificeHelper;
import com.breakinblocks.neovitae.common.item.soul.SentientToolHelper;
import com.breakinblocks.neovitae.common.tag.NVTags;
import com.breakinblocks.neovitae.ritual.Ritual;
import com.breakinblocks.neovitae.spiritus.ISpiritus;
import com.breakinblocks.neovitae.spiritus.ISpiritusGem;
import com.klikli_dev.occultism.common.blockentity.GoldenSacrificialBowlBlockEntity;
import com.klikli_dev.occultism.common.entity.familiar.DeerFamiliarEntity;
import com.klikli_dev.occultism.common.entity.job.SpiritJob;
import com.klikli_dev.occultism.common.entity.job.SpiritJobFactory;
import com.klikli_dev.occultism.common.entity.spirit.SpiritEntity;
import com.klikli_dev.occultism.common.item.spirit.calling.ItemModes;
import com.klikli_dev.occultism.crafting.recipe.RitualRecipe;
import com.klikli_dev.occultism.registry.OccultismEffects;
import com.klikli_dev.occultism.util.ItemNBTUtil;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

@GameTestHolder(Constants.Mod.MODID)
@PrefixGameTestTemplate(false)
public class AnimusOccultismTests {
    private static final String TEMPLATE = "empty_5x5x7";
    private static final List<String> RITUALS = List.of("summon_forge_gatherer", "summon_altar_tormentor",
        "craft_bound_blood_miner", "craft_fragment_healing", "craft_spiritus_gem_greater", "craft_activation_crystal_awakened");

    private static ResourceLocation id(String id) {
        return ResourceLocation.parse(id);
    }

    private static Block block(String id) {
        return BuiltInRegistries.BLOCK.getOptional(id(id)).orElseThrow();
    }

    private static ItemStack item(String id) {
        return new ItemStack(BuiltInRegistries.ITEM.getOptional(id(id)).orElseThrow());
    }

    private static EntityType<?> type(String id) {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(id(id)).orElseThrow();
    }

    private static boolean near(double a, double b) {
        return Math.abs(a - b) < 0.01;
    }

    private static IAnima anima(UUID owner, int ev) {
        IAnima anima = NeoVitaeAPI.getInstance().getAnima(owner);
        anima.set(AnimaTicket.create(ev), ev);
        return anima;
    }

    private static ServerPlayer player(GameTestHelper h) {
        var server = h.getLevel().getServer();
        UUID uuid = UUID.randomUUID();
        GameProfile profile = new GameProfile(uuid, "Occ" + uuid.toString().substring(0, 8));
        ServerPlayer player = new ServerPlayer(server, h.getLevel(), profile, ClientInformation.createDefault());
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        player.connection = new ServerGamePacketListenerImpl(server, connection, player,
                CommonListenerCookie.createInitial(profile, false)) {
            @Override
            public void send(Packet<?> packet) {
            }

            @Override
            public void send(Packet<?> packet, @Nullable PacketSendListener listener) {
            }
        };
        BlockPos pos = h.absolutePos(new BlockPos(2, 2, 2));
        player.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        player.gameMode.changeGameModeForPlayer(GameType.SURVIVAL);
        h.getLevel().addNewPlayer(player);
        return player;
    }

    private static void leave(GameTestHelper h, ServerPlayer player) {
        h.getLevel().removePlayerImmediately(player, Entity.RemovalReason.DISCARDED);
    }

    private static MasterRitualStoneBlockEntity buildRitual(GameTestHelper h, BlockPos pos, Ritual ritual) {
        h.getLevel().setBlockAndUpdate(pos, block("neovitae:master_ritual_stone").defaultBlockState());
        ritual.gatherComponents(component -> {
            Block rune = BuiltInRegistries.BLOCK.stream()
                .filter(b -> b instanceof BlockRitualStone stone && stone.getRuneType() == component.runeType())
                .findFirst().orElseThrow();
            h.getLevel().setBlockAndUpdate(pos.offset(component.offset()), rune.defaultBlockState());
        });
        return (MasterRitualStoneBlockEntity) h.getLevel().getBlockEntity(pos);
    }

    private static void clearRitual(GameTestHelper h, BlockPos pos, Ritual ritual) {
        ritual.gatherComponents(component -> h.getLevel().removeBlock(pos.offset(component.offset()), false));
        h.getLevel().removeBlock(pos, false);
    }

    private static double spiritus(GameTestHelper h, BlockPos pos, SpiritusType type) {
        return NeoVitaeAPI.getInstance().getSpiritusHandler().getCurrentSpiritus(h.getLevel(), pos, type);
    }

    @SuppressWarnings("unchecked")
    private static RecipeHolder<RitualRecipe> ritual(GameTestHelper h, String id) {
        return (RecipeHolder<RitualRecipe>) h.getLevel().getRecipeManager().byKey(id(id)).orElseThrow();
    }

    private static RecipeHolder<RitualRecipe> ritualWanting(GameTestHelper h, EntityType<?> victim) {
        return h.getLevel().getRecipeManager().getRecipes().stream()
            .filter(holder -> holder.value() instanceof RitualRecipe recipe && recipe.requiresSacrifice()
                && victim.is(recipe.getEntityToSacrifice()))
            .map(holder -> ritual(h, holder.id().toString()))
            .findFirst().orElseThrow();
    }

    private static GoldenSacrificialBowlBlockEntity bowl(GameTestHelper h, BlockPos pos) {
        h.getLevel().setBlockAndUpdate(pos, block("occultism:golden_sacrificial_bowl").defaultBlockState());
        return (GoldenSacrificialBowlBlockEntity) h.getLevel().getBlockEntity(pos);
    }

    private static <T extends Mob> T spawn(GameTestHelper h, EntityType<T> type, BlockPos pos) {
        T mob = type.create(h.getLevel());
        mob.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        h.getLevel().addFreshEntity(mob);
        return mob;
    }

    private static SpiritEntity spirit(GameTestHelper h, String id, BlockPos pos) {
        return (SpiritEntity) spawn(h, (EntityType<? extends Mob>) type(id), pos);
    }

    private static void giveJob(SpiritEntity spirit, SpiritJobFactory factory) {
        SpiritJob job = factory.create(spirit);
        job.init();
        spirit.setJob(job);
    }

    private static void floor(GameTestHelper h) {
        for (int x = 0; x < 5; x++) {
            for (int z = 0; z < 5; z++) {
                h.setBlock(new BlockPos(x, 1, z), Blocks.STONE);
                for (int y = 2; y < 5; y++) {
                    if (x == 0 || z == 0 || x == 4 || z == 4) {
                        h.setBlock(new BlockPos(x, y, z), Blocks.GLASS);
                    }
                }
            }
        }
    }

    private static void ritualKill(GameTestHelper h, LivingEntity victim) {
        victim.hurt(h.getLevel().damageSources().source(NVDamageSources.RITUAL), 10000);
    }

    @GameTest(template = TEMPLATE)
    public void occultism_recipes_and_values_load(GameTestHelper h) {
        var recipes = h.getLevel().getRecipeManager();
        for (String name : RITUALS) {
            RitualRecipe recipe = ritual(h, "animusnv:ritual/" + name).value();
            h.assertTrue(recipe.getRitual() != null && recipe.getPentacle() != null, name + " has a ritual and a pentacle");
            h.assertTrue(PentacleCost.get(recipe.getRitualDummy()) > 0, name + " costs EV");
            h.assertTrue(recipe.getIngredients().stream().allMatch(i -> i.getItems().length > 0), name + " can be supplied");
        }
        for (String name : List.of("array/sigil_third_eye", "crushing/hellforged_dust_from_raw", "crushing/hellforged_dust_from_ingot",
            "miner/blood/sulfur", "miner/blood/redstone", "miner/blood/quartz", "miner/blood/gunpowder", "miner/blood/gold",
            "miner/blood/raw_demonite", "miner/blood/spiritus_crystal", "miner/blood/weak_blood_shard", "miner/master/raw_demonite",
            "miner/eldritch/raw_demonite", "spirit_fire/sulfur", "spirit_fire/blood_sapling")) {
            h.assertTrue(recipes.byKey(id("animusnv:" + name)).isPresent(), name + " loads");
        }
        BuiltInRegistries.ENTITY_TYPE.stream().filter(t -> BuiltInRegistries.ENTITY_TYPE.getKey(t).getNamespace().equals("occultism"))
            .forEach(t -> {
                if (SpiritTier.of(t) != null) {
                    h.assertTrue(EntitySacrificeHelper.hasCustomValue(t), t + " has an EV value");
                }
                String path = BuiltInRegistries.ENTITY_TYPE.getKey(t).getPath();
                if (path.endsWith("_familiar") || path.startsWith("demonic_")) {
                    h.assertTrue(t.is(NVTags.Entities.NO_SACRIFICE) && t.is(NVTags.Entities.WELL_OF_SUFFERING_BLACKLIST),
                        t + " is protected");
                }
                if (path.startsWith("possessed_") || path.startsWith("wild_")) {
                    h.assertTrue(SpiritTier.of(t) == SpiritTier.WILD, t + " counts as a wild spirit");
                }
            });
        h.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void ritual_kills_feed_a_waiting_pentacle(GameTestHelper h) {
        BlockPos pos = h.absolutePos(new BlockPos(2, 2, 2));
        ServerPlayer player = player(h);
        GoldenSacrificialBowlBlockEntity bowl = bowl(h, pos);
        try {
            h.assertTrue(bowl.startRitual(player, ItemStack.EMPTY, ritualWanting(h, EntityType.COW)), "the pentacle starts");
            h.assertTrue(PentacleHelper.isWaiting(bowl), "and waits");

            ritualKill(h, spawn(h, EntityType.ZOMBIE, pos.above()));
            h.assertTrue(PentacleHelper.isWaiting(bowl), "the wrong creature does not count");

            Mob burnt = spawn(h, EntityType.COW, pos.above());
            burnt.hurt(h.getLevel().damageSources().lava(), 10000);
            h.assertTrue(!burnt.isAlive() && PentacleHelper.isWaiting(bowl), "an accident does not count");

            Mob distant = spawn(h, EntityType.COW, pos.above(9));
            ritualKill(h, distant);
            h.assertTrue(!distant.isAlive() && PentacleHelper.isWaiting(bowl), "a kill out of range does not count");

            ritualKill(h, spawn(h, EntityType.COW, pos.above()));
            h.assertTrue(bowl.sacrificeFulfilled(), "a ritual kill counts");
        } finally {
            bowl.stopRitual(false);
            h.getLevel().removeBlock(pos, false);
            leave(h, player);
        }
        h.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void substitute_sacrifice_charges_by_creature(GameTestHelper h) {
        BlockPos pos = h.absolutePos(new BlockPos(2, 2, 2));
        BlockPos bowlPos = pos.above(4);
        ServerPlayer player = player(h);
        Ritual ritual = OccultismCompat.SUBSTITUTE_SACRIFICE.get();
        GoldenSacrificialBowlBlockEntity bowl = bowl(h, bowlPos);
        try {
            int villager = PentacleHelper.price(EntityType.VILLAGER);
            h.assertTrue(villager == AnimusConfig.occultism.substituteCostlyPrice.get(), "villagers use the costly price");
            BuiltInRegistries.ENTITY_TYPE.stream().filter(t -> t != EntityType.PLAYER && !t.is(PentacleHelper.COSTLY_SACRIFICES))
                .forEach(t -> h.assertTrue(PentacleHelper.price(t) < villager, t + " costs less than a villager"));
            h.assertTrue(PentacleHelper.price(EntityType.COW) > PentacleHelper.price(EntityType.CHICKEN), "price follows health");

            IAnima anima = anima(player.getUUID(), 200000);
            var master = buildRitual(h, pos, ritual);
            h.assertTrue(master.activateRitual(ritual, player, 4), "activates");
            h.assertTrue(anima.getCurrentEV() == 195000, "activation costs 5000, left " + anima.getCurrentEV());
            master.performRitual();
            h.assertTrue(anima.getCurrentEV() == 195000, "an idle bowl costs nothing");

            for (EntityType<?> victim : List.of(EntityType.COW, EntityType.VILLAGER)) {
                RecipeHolder<RitualRecipe> recipe = ritualWanting(h, victim);
                int price = PentacleHelper.findSubstitute(recipe.value()).orElseThrow().price();
                bowl.startRitual(player, ItemStack.EMPTY, recipe);
                anima(player.getUUID(), price - 1);
                master.performRitual();
                h.assertTrue(PentacleHelper.isWaiting(bowl) && anima.getCurrentEV() == price - 1, "cannot be bought short");
                anima(player.getUUID(), price + 7);
                master.performRitual();
                h.assertTrue(bowl.sacrificeFulfilled() && anima.getCurrentEV() == 7, victim + " bought for " + price);
                master.performRitual();
                h.assertTrue(anima.getCurrentEV() == 7, "and only once");
                bowl.stopRitual(false);
            }
            h.assertTrue(PentacleHelper.findSubstitute(ritualWanting(h, EntityType.VILLAGER).value()).orElseThrow().price() == villager,
                "a villager sacrifice costs the villager price");
            master.stopRitual(Ritual.BreakType.DEACTIVATE);
        } finally {
            h.getLevel().removeBlock(bowlPos, false);
            clearRitual(h, pos, ritual);
            leave(h, player);
        }
        h.succeed();
    }

    @GameTest(template = TEMPLATE, batch = "occultism_banishment")
    public void banishment_takes_only_your_spirits(GameTestHelper h) {
        BlockPos pos = h.absolutePos(new BlockPos(2, 2, 2));
        ServerPlayer player = player(h);
        ServerPlayer other = player(h);
        Ritual ritual = OccultismCompat.SPIRIT_BANISHMENT.get();
        SpiritEntity theirs = spirit(h, "occultism:djinni", pos.above(2));
        theirs.tame(other);
        var handler = NeoVitaeAPI.getInstance().getSpiritusHandler();
        try {
            for (SpiritusType type : SpiritusType.values()) {
                handler.drainSpiritus(h.getLevel(), pos, type, spiritus(h, pos, type));
            }
            anima(player.getUUID(), 100000);
            var master = buildRitual(h, pos, ritual);
            h.assertTrue(!master.activateRitual(ritual, player, 4), "refuses to start with none of your spirits");

            SpiritEntity djinni = spirit(h, "occultism:djinni", pos.above(2));
            djinni.tame(player);
            djinni.inventory.setStackInSlot(0, new ItemStack(Items.EMERALD, 3));
            SpiritEntity foliot = spirit(h, "occultism:foliot", pos.above(3));
            foliot.tame(player);
            h.assertTrue(master.activateRitual(ritual, player, 4), "starts with yours");

            double max = handler.getMaxSpiritus(h.getLevel(), pos, SpiritusType.INVICTUS);
            handler.addSpiritus(h.getLevel(), pos, SpiritusType.INVICTUS, max);
            double rawMax = handler.getMaxSpiritus(h.getLevel(), pos, SpiritusType.RAW);
            handler.addSpiritus(h.getLevel(), pos, SpiritusType.RAW, rawMax);
            master.performRitual();
            h.assertTrue(djinni.isAlive() && foliot.isAlive(), "waits while the chunk is full");

            handler.drainSpiritus(h.getLevel(), pos, SpiritusType.INVICTUS, max);
            handler.drainSpiritus(h.getLevel(), pos, SpiritusType.RAW, rawMax);
            master.performRitual();
            h.assertTrue(djinni.isRemoved() && !foliot.isRemoved(), "one each cycle, nearest first");
            h.assertTrue(near(spiritus(h, pos, SpiritusType.INVICTUS), SpiritTier.DJINNI.killSpiritus()
                * AnimusConfig.occultism.banishmentMultiplier.get()), "leaves its Spiritus");
            h.assertTrue(h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(6)).stream()
                .anyMatch(drop -> drop.getItem().is(Items.EMERALD) && drop.getItem().getCount() == 3), "drops what it carried");
            master.performRitual();
            h.assertTrue(foliot.isRemoved() && !theirs.isRemoved(), "other players' spirits are left alone");
            h.assertTrue(near(spiritus(h, pos, SpiritusType.RAW), SpiritTier.FOLIOT.killSpiritus()
                * AnimusConfig.occultism.banishmentMultiplier.get()), "the Foliot leaves Raw Spiritus");
            master.performRitual();
            h.assertTrue(!master.isActive(), "ends when none are left");
        } finally {
            theirs.discard();
            for (SpiritusType type : SpiritusType.values()) {
                handler.drainSpiritus(h.getLevel(), pos, type, spiritus(h, pos, type));
            }
            clearRitual(h, pos, ritual);
            leave(h, player);
            leave(h, other);
        }
        h.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void sentient_kills_release_spiritus(GameTestHelper h) {
        BlockPos pos = h.absolutePos(new BlockPos(2, 2, 2));
        ServerPlayer player = player(h);
        try {
            for (SpiritTier tier : SpiritTier.values()) {
                String victim = tier == SpiritTier.WILD ? "occultism:possessed_skeleton" : "occultism:" + tier.name().toLowerCase();
                for (boolean sentient : new boolean[]{false, true}) {
                    player.setItemInHand(InteractionHand.MAIN_HAND, sentient ? item("neovitae:sentient_sword") : new ItemStack(Items.IRON_SWORD));
                    Mob mob = spawn(h, (EntityType<? extends Mob>) type(victim), pos);
                    mob.hurt(h.getLevel().damageSources().playerAttack(player), 1000000);
                    h.assertTrue(!mob.isAlive(), victim + " dies");
                    List<ItemEntity> drops = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2),
                        drop -> drop.getItem().getItem() instanceof ISpiritus essence && essence.getType(drop.getItem()) == tier.spiritus);
                    double dropped = drops.stream().mapToDouble(drop ->
                        ((ISpiritus) drop.getItem().getItem()).getSpiritus(tier.spiritus, drop.getItem())).sum();
                    if (sentient) {
                        h.assertTrue(dropped >= tier.killSpiritus() - 0.01, victim + " releases " + dropped);
                    } else {
                        h.assertTrue(dropped == 0, victim + " gives nothing to an iron sword");
                    }
                    drops.forEach(Entity::discard);
                }
            }
        } finally {
            leave(h, player);
        }
        h.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void pentacle_crafts_charge_refund_and_bind(GameTestHelper h) {
        BlockPos pos = h.absolutePos(new BlockPos(2, 2, 2));
        ServerPlayer player = player(h);
        GoldenSacrificialBowlBlockEntity bowl = bowl(h, pos);
        try {
            RecipeHolder<RitualRecipe> recipe = ritual(h, "animusnv:ritual/craft_bound_blood_miner");
            int cost = PentacleCost.get(recipe.value().getRitualDummy());
            IAnima anima = anima(player.getUUID(), cost - 1);
            h.assertTrue(!bowl.startRitual(player, ItemStack.EMPTY, recipe), "refuses without enough EV");
            h.assertTrue(anima.getCurrentEV() == cost - 1, "and neither charges nor refunds, left " + anima.getCurrentEV());
            h.assertTrue(!bowl.startRitual(null, ItemStack.EMPTY, recipe), "refuses without a caster");

            anima(player.getUUID(), cost + 5);
            h.assertTrue(bowl.startRitual(player, ItemStack.EMPTY, recipe), "starts");
            h.assertTrue(anima.getCurrentEV() == 5, "charges the caster");
            bowl.stopRitual(false);
            h.assertTrue(anima.getCurrentEV() == cost + 5, "refunds an interruption");

            bowl.startRitual(player, ItemStack.EMPTY, recipe);
            ItemStack book = item("occultism:book_of_binding_bound_afrit");
            ItemNBTUtil.setBoundSpiritName(book, "Testus");
            bowl.itemStackHandler.setStackInSlot(0, book);
            bowl.stopRitual(true);
            h.assertTrue(anima.getCurrentEV() == 5, "a finished ritual keeps the EV");
            ItemStack miner = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(pos).inflate(2)).stream()
                .map(ItemEntity::getItem).filter(stack -> stack.is(OccultismCompat.BOUND_BLOOD_MINER.get())).findFirst().orElse(ItemStack.EMPTY);
            h.assertTrue(!miner.isEmpty(), "crafts the miner");
            Binding binding = miner.get(NVDataComponents.BINDING.get());
            h.assertTrue(binding != null && binding.uuid().equals(player.getUUID()), "bound to the caster");
            h.assertTrue(ItemNBTUtil.getBoundSpiritName(miner).equals("Testus"), "keeps the spirit's name");
        } finally {
            h.getLevel().removeBlock(pos, false);
            leave(h, player);
        }
        h.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void pentacle_summons_give_a_working_book(GameTestHelper h) {
        BlockPos pos = h.absolutePos(new BlockPos(2, 2, 2));
        ServerPlayer player = player(h);
        GoldenSacrificialBowlBlockEntity bowl = bowl(h, pos);
        try {
            for (String name : List.of("forge_gatherer", "altar_tormentor")) {
                RecipeHolder<RitualRecipe> recipe = ritual(h, "animusnv:ritual/summon_" + name);
                anima(player.getUUID(), 1000000);
                player.getInventory().clearContent();
                h.assertTrue(bowl.startRitual(player, ItemStack.EMPTY, recipe), name + " starts");
                ItemStack binding = recipe.value().getActivationItem().getItems()[0].copy();
                ItemNBTUtil.setBoundSpiritName(binding, "Testus");
                bowl.itemStackHandler.setStackInSlot(0, binding);
                bowl.stopRitual(true);

                ItemStack book = player.getInventory().items.stream()
                    .filter(stack -> stack.is(BuiltInRegistries.ITEM.get(id("animusnv:book_of_calling_" + name)))).findFirst().orElse(ItemStack.EMPTY);
                h.assertTrue(!book.isEmpty(), name + " gives its book");
                SpiritEntity spirit = (SpiritEntity) h.getLevel().getEntity(ItemNBTUtil.getSpiritEntityUUID(book));
                h.assertTrue(spirit != null && spirit.isOwnedBy(player), name + " is bound to the caster");
                SpiritJob job = spirit.getJob().orElseThrow();
                h.assertTrue(job.getFactoryID().equals(id("animusnv:" + name)), "with its job, got " + job.getFactoryID());

                BlockPos target = pos.above(2);
                h.getLevel().setBlockAndUpdate(target, block(name.equals("forge_gatherer") ? "neovitae:hellfire_forge" : "neovitae:ara_vitae").defaultBlockState());
                ItemModes.SET_DEPOSIT.handle(h.getLevel().getBlockEntity(target), player, h.getLevel(), target, book, Direction.UP);
                h.assertTrue(spirit.getDepositPosition().filter(target::equals).isPresent(), name + " accepts its workplace from the book");
                h.getLevel().removeBlock(target, false);

                SpiritEntity reloaded = (SpiritEntity) spirit.getType().create(h.getLevel());
                reloaded.load(spirit.saveWithoutId(new CompoundTag()));
                h.assertTrue(reloaded.getJob().orElseThrow().getClass() == job.getClass(), name + " keeps its job after a reload");
                spirit.discard();
            }
        } finally {
            h.getLevel().removeBlock(pos, false);
            leave(h, player);
        }
        h.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void blood_miner_spends_ev_instead_of_durability(GameTestHelper h) {
        UUID owner = UUID.randomUUID();
        int price = AnimusConfig.occultism.minerEvPerDurability.get();
        ItemStack miner = new ItemStack(OccultismCompat.BOUND_BLOOD_MINER.get());
        miner.hurtAndBreak(1, h.getLevel(), null, broken -> {});
        h.assertTrue(miner.getDamageValue() == 1, "an unbound miner wears out");

        miner.set(NVDataComponents.BINDING.get(), new Binding(owner, "Owner"));
        IAnima anima = anima(owner, price * 3);
        miner.hurtAndBreak(1, h.getLevel(), null, broken -> {});
        h.assertTrue(miner.getDamageValue() == 0 && anima.getCurrentEV() == price, "a bound one pays for the work and a repair");
        miner.hurtAndBreak(1, h.getLevel(), null, broken -> {});
        h.assertTrue(miner.getDamageValue() == 0 && anima.getCurrentEV() == 0, "no repair is charged when undamaged");
        miner.hurtAndBreak(1, h.getLevel(), null, broken -> {});
        h.assertTrue(miner.getDamageValue() == 1, "wears out again once the EV is gone");
        h.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void third_eye_sigil_costs_ev(GameTestHelper h) {
        ServerPlayer player = player(h);
        try {
            int cost = AnimusConfig.occultism.thirdEyeEvPerSecond.get();
            ItemStack sigil = new ItemStack(OccultismCompat.SIGIL_THIRD_EYE.get());
            IAnima anima = anima(player.getUUID(), cost);
            h.assertTrue(ThirdEyeSigilEffect.openThirdEye(player, sigil) && anima.getCurrentEV() == 0, "pays for a second");
            h.assertTrue(player.hasEffect(OccultismEffects.THIRD_EYE), "opens the third eye");
            player.removeAllEffects();
            h.assertTrue(!ThirdEyeSigilEffect.openThirdEye(player, sigil) && !player.hasEffect(OccultismEffects.THIRD_EYE), "does nothing without EV");
        } finally {
            leave(h, player);
        }
        h.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void spirit_pact_strengthens_familiars(GameTestHelper h) {
        ServerPlayer player = player(h);
        DeerFamiliarEntity deer = (DeerFamiliarEntity) spawn(h, (EntityType<? extends Mob>) type("occultism:deer_familiar"),
            h.absolutePos(new BlockPos(2, 2, 2)));
        SpiritPactHandler handler = new SpiritPactHandler();
        try {
            deer.setFamiliarOwner(player);
            h.assertTrue(SpiritPactHandler.activeFamiliars(player).size() == 1, "finds the familiar");
            handler.refresh(player);
            h.assertTrue(!player.hasEffect(MobEffects.MOVEMENT_SPEED), "nothing without the armor");
            for (String slot : List.of("helmet", "plate", "leggings", "boots")) {
                ItemStack armor = item("neovitae:sentient_" + slot);
                player.setItemSlot(player.getEquipmentSlotForItem(armor), armor);
            }
            handler.refresh(player);
            h.assertTrue(SentientUpgradeHelper.getExperience(player, SpiritPactHandler.SPIRIT_PACT) > 0, "trains near a familiar");
            h.assertTrue(!player.hasEffect(MobEffects.MOVEMENT_SPEED), "no bonus before the first level");

            SentientUpgradeHelper.addExperience(player, SpiritPactHandler.SPIRIT_PACT, 600);
            handler.refresh(player);
            h.assertTrue(player.getEffect(MobEffects.MOVEMENT_SPEED).getAmplifier() == 1, "one level stronger");
            h.assertTrue(!player.hasEffect(OccultismEffects.THIRD_EYE), "no third eye yet");
            handler.refresh(player);
            h.assertTrue(player.getEffect(MobEffects.MOVEMENT_SPEED).getAmplifier() == 1, "the bonus does not build on itself");

            SentientUpgradeHelper.addExperience(player, SpiritPactHandler.SPIRIT_PACT, 2400);
            handler.refresh(player);
            h.assertTrue(SentientUpgradeHelper.getUpgradeLevel(player, SpiritPactHandler.SPIRIT_PACT) == 2, "reaches level 2");
            h.assertTrue(player.getEffect(MobEffects.MOVEMENT_SPEED).getAmplifier() == 1, "still one level stronger at level 2");
            h.assertTrue(player.hasEffect(OccultismEffects.THIRD_EYE), "third eye opens at level 2");
            player.removeEffect(OccultismEffects.THIRD_EYE);

            SentientUpgradeHelper.addExperience(player, SpiritPactHandler.SPIRIT_PACT, 6000);
            handler.refresh(player);
            h.assertTrue(player.getEffect(MobEffects.MOVEMENT_SPEED).getAmplifier() == 2, "two levels stronger at level 3");
            h.assertTrue(player.hasEffect(OccultismEffects.THIRD_EYE), "with third eye");
        } finally {
            deer.discard();
            leave(h, player);
        }
        h.succeed();
    }

    @GameTest(template = TEMPLATE)
    public void tormentor_spares_the_protected(GameTestHelper h) {
        BlockPos pos = h.absolutePos(new BlockPos(2, 2, 2));
        ServerPlayer player = player(h);
        try {
            h.assertTrue(AltarTormentorJob.canTorment(spawn(h, EntityType.COW, pos)), "a cow is fair game");
            h.assertTrue(!AltarTormentorJob.canTorment(spawn(h, EntityType.VILLAGER, pos)), "villagers are spared");
            h.assertTrue(!AltarTormentorJob.canTorment(spawn(h, EntityType.IRON_GOLEM, pos)), "golems are spared");
            h.assertTrue(!AltarTormentorJob.canTorment(spirit(h, "occultism:djinni", pos)), "spirits are spared");
            h.assertTrue(!AltarTormentorJob.canTorment(spawn(h, (EntityType<? extends Mob>) type("occultism:deer_familiar"), pos)), "familiars are spared");
            var wolf = spawn(h, EntityType.WOLF, pos);
            h.assertTrue(AltarTormentorJob.canTorment(wolf), "a wild wolf is fair game");
            wolf.tame(player);
            h.assertTrue(!AltarTormentorJob.canTorment(wolf), "a tamed one is spared");
            Mob named = spawn(h, EntityType.PIG, pos);
            named.setCustomName(Component.literal("Hamlet"));
            h.assertTrue(!AltarTormentorJob.canTorment(named), "named creatures are spared");
        } finally {
            leave(h, player);
        }
        h.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 400, batch = "occultism_gatherer")
    public void gatherer_feeds_the_forge_by_itself(GameTestHelper h) {
        floor(h);
        BlockPos forgePos = h.absolutePos(new BlockPos(1, 2, 1));
        h.getLevel().setBlockAndUpdate(forgePos, block("neovitae:hellfire_forge").defaultBlockState());
        HellfireForgeBlockEntity forge = (HellfireForgeBlockEntity) h.getLevel().getBlockEntity(forgePos);
        ItemStack essence = SentientToolHelper.getSoulItemForType(SpiritusType.RAW).createSpiritus(10);
        h.assertTrue(!ForgeGathererJob.accepts(forge, essence), "no gem means no Spiritus");
        forge.inv.setStackInSlot(HellfireForgeBlockEntity.GEM_SLOT, item("neovitae:spiritus_gem_petty"));
        forge.inv.setStackInSlot(0, new ItemStack(Items.BONE, 2));
        h.assertTrue(!ForgeGathererJob.accepts(forge, new ItemStack(Items.ROTTEN_FLESH)), "unrelated drops are ignored");

        SpiritEntity djinni = spirit(h, "occultism:djinni", h.absolutePos(new BlockPos(2, 2, 2)));
        giveJob(djinni, OccultismCompat.FORGE_GATHERER.get());
        BlockPos far = h.absolutePos(new BlockPos(3, 2, 3));
        for (ItemStack stack : List.of(essence, new ItemStack(Items.BONE, 3), new ItemStack(Items.ROTTEN_FLESH))) {
            h.getLevel().addFreshEntity(new ItemEntity(h.getLevel(), far.getX() + 0.5, far.getY(), far.getZ() + 0.5, stack, 0, 0, 0));
        }
        h.succeedWhen(() -> {
            ItemStack gem = forge.inv.getStackInSlot(HellfireForgeBlockEntity.GEM_SLOT);
            double held = ((ISpiritusGem) gem.getItem()).getSpiritus(SpiritusType.RAW, gem);
            h.assertTrue(near(held, 10), "the gem holds " + held);
            h.assertTrue(forge.inv.getStackInSlot(0).getCount() == 5, "bones are topped up, now " + forge.inv.getStackInSlot(0).getCount());
            h.assertTrue(djinni.inventory.getStackInSlot(0).isEmpty(), "nothing is left in hand");
            h.assertTrue(h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(forgePos).inflate(5)).stream()
                .anyMatch(drop -> drop.getItem().is(Items.ROTTEN_FLESH)), "the rotten flesh is still there");
        });
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 400, batch = "occultism_tormentor")
    public void tormentor_fills_the_altar_by_itself(GameTestHelper h) {
        floor(h);
        BlockPos altarPos = h.absolutePos(new BlockPos(1, 2, 1));
        h.getLevel().setBlockAndUpdate(altarPos, block("neovitae:ara_vitae").defaultBlockState());
        AraVitaeTile altar = (AraVitaeTile) h.getLevel().getBlockEntity(altarPos);
        SpiritEntity afrit = spirit(h, "occultism:afrit", h.absolutePos(new BlockPos(2, 2, 2)));
        giveJob(afrit, OccultismCompat.ALTAR_TORMENTOR.get());
        Mob cow = spawn(h, EntityType.COW, h.absolutePos(new BlockPos(3, 2, 3)));
        int expected = EntitySacrificeHelper.calculateEV(cow, AnimusConfig.occultism.tormentorDamage.get().floatValue());
        h.succeedWhen(() -> {
            h.assertTrue(altar.getCurrentBlood() + altar.getInputTank() + altar.getOutputTank() >= expected,
                "the altar holds " + altar.getCurrentBlood());
            h.assertTrue(cow.getHealth() < cow.getMaxHealth(), "the cow was hurt");
        });
    }
}
