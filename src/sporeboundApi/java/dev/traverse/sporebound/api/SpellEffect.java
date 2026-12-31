package dev.traverse.sporebound.api;

import com.mojang.serialization.MapCodec;
import dev.traverse.sporebound.effect.SporePalette;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

/** Compile-only declarations for the Sporebound 1.0.2 spell API. */
// Signatures updated to match Sporebound 1.0.6.
public interface SpellEffect {
    ResourceKey<Registry<MapCodec<? extends SpellEffect>>> REGISTRY_KEY = null;
    MapCodec<? extends SpellEffect> codec();
    boolean canAffect(Level level, Player player, HitResult hit);
    void affect(ServerLevel level, Player player, HitResult hit, SporePalette palette);
    boolean canAffectSelf(Level level, Player player, SporePalette palette, boolean lasting);
    void affectSelf(ServerLevel level, Player player, SporePalette palette, boolean lasting);
}
