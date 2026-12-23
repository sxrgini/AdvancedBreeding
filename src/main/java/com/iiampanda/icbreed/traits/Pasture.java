package com.iiampanda.icbreed.traits;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

import com.iiampanda.icbreed.IcBreedConfig;
import com.iiampanda.icbreed.block.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Works out whether an animal stands in a Pen, a Barn or on Open Pasture. */
public final class Pasture {
    public enum Kind { PEN, BARN, OPEN }

    public static final class Region {
        public Kind kind = Kind.OPEN;
        public final List<BlockPos> tiles = new ArrayList<>();
        public final List<BlockPos> roofed = new ArrayList<>();
        public final List<BlockPos> troughs = new ArrayList<>();
        long expires;

        public boolean enclosed() {
            return kind != Kind.OPEN;
        }
    }

    private static final Direction[] SIDES = {Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};
    private static final long TTL = 100L;
    private static final Map<Object, Map<Long, Region>> CACHE = new WeakHashMap<>();

    private Pasture() {
    }

    private static boolean blocks(ServerLevel level, BlockPos pos) {
        if (!level.hasChunkAt(pos)) return true;
        BlockState state = level.getBlockState(pos);
        VoxelShape shape = state.getCollisionShape(level, pos);
        return !shape.isEmpty() && shape.max(net.minecraft.core.Direction.Axis.Y) > 0.5;
    }

    private static boolean hasFloor(ServerLevel level, BlockPos pos) {
        BlockPos below = pos.below();
        if (!level.hasChunkAt(below)) return false;
        if (level.getFluidState(below).is(net.minecraft.tags.FluidTags.WATER)) return true;
        return !level.getBlockState(below).getCollisionShape(level, below).isEmpty() || blocks(level, below);
    }

    private static boolean roof(ServerLevel level, BlockPos pos) {
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int i = 1; i <= 6; i++) {
            p.set(pos.getX(), pos.getY() + i, pos.getZ());
            if (!level.hasChunkAt(p)) return false;
            BlockState s = level.getBlockState(p);
            if (!s.getCollisionShape(level, p).isEmpty()) return true;
        }
        return false;
    }

    public static Region regionAt(ServerLevel level, BlockPos start) {
        Map<Long, Region> map = CACHE.computeIfAbsent(level, k -> new HashMap<>());
        long now = level.getGameTime();
        Region cached = map.get(start.asLong());
        if (cached != null && cached.expires > now) return cached;
        if (map.size() > 20000) map.clear();
        Region r = new Region();
        r.expires = now + TTL;
        int max = IcBreedConfig.get().penMaxTiles;
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        java.util.Set<BlockPos> seen = new java.util.HashSet<>();
        boolean closed = !blocks(level, start);
        BlockPos s0 = start.immutable();
        seen.add(s0);
        queue.add(s0);
        while (closed && !queue.isEmpty()) {
            BlockPos pos = queue.poll();
            if (!hasFloor(level, pos)) {
                closed = false;
                break;
            }
            for (Direction d : SIDES) {
                BlockPos n = pos.relative(d);
                if (seen.contains(n) || blocks(level, n)) continue;
                if (seen.size() >= max) {
                    closed = false;
                    break;
                }
                seen.add(n);
                queue.add(n);
            }
            if (!closed) break;
        }
        r.tiles.addAll(seen);
        if (closed) {
            for (BlockPos t : seen) {
                if (roof(level, t)) r.roofed.add(t);
                if (level.getBlockState(t).is(ModBlocks.FOOD_TROUGH)) r.troughs.add(t);
            }
            r.kind = r.roofed.size() * 2 >= seen.size() ? Kind.BARN : Kind.PEN;
        }
        for (BlockPos t : seen) map.put(t.asLong(), r);
        map.put(start.asLong(), r);
        return r;
    }

    public static Region regionOf(Mob m) {
        if (!(m.level() instanceof ServerLevel level)) return new Region();
        return regionAt(level, m.blockPosition());
    }

    /** Damage multiplier for tamed animals that are hurt by monsters while out on open pasture. */
    public static double danger(Mob m, net.minecraft.world.damagesource.DamageSource source) {
        if (!(m.level() instanceof ServerLevel level) || !(source.getEntity() instanceof net.minecraft.world.entity.monster.Monster)) return 1.0;
        double mult = IcBreedConfig.get().pastureDamageMultiplier;
        if (mult == 1.0 || !com.iiampanda.icbreed.genetics.Genetics.supports(m) || !com.iiampanda.icbreed.genetics.Genetics.isTamed(m)) return 1.0;
        if (StayPut.mode(m) == StayPut.Mode.FOLLOW) return 1.0; // following its owner counts as protected
        return regionAt(level, m.blockPosition()).enclosed() ? 1.0 : mult;
    }

    public static String label(Kind k) {
        return switch (k) {
            case PEN -> "advbreeding.pasture.pen";
            case BARN -> "advbreeding.pasture.barn";
            case OPEN -> "advbreeding.pasture.open";
        };
    }
}
