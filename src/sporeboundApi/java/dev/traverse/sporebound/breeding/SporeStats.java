package dev.traverse.sporebound.breeding;

public record SporeStats(int growth, int gain, int drift) {
    public static final SporeStats ZERO = null;
}
