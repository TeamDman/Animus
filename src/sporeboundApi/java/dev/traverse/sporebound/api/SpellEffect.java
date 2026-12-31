package dev.traverse.sporebound.api;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/** Compile-only declarations for the Sporebound 1.0.2 spell API. */
public interface SpellEffect {
    ResourceKey<Registry<MapCodec<? extends SpellEffect>>> REGISTRY_KEY = null;
    MapCodec<? extends SpellEffect> codec();
    boolean canAffect(Level level, Player player, HitResult hit);
    void affect(ServerLevel level, Player player, HitResult hit);
}
