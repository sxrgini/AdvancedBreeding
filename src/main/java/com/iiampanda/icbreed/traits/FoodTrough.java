package com.iiampanda.icbreed.traits;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.iiampanda.icbreed.block.FoodTroughBlockEntity;
import com.iiampanda.icbreed.block.ModBlocks;
import com.iiampanda.icbreed.genetics.Genetics;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Hungry tamed animals walk to a nearby Food Trough and eat from it. */
public final class FoodTrough {
    private static final int RANGE = 10;
    private static final int RANGE_Y = 4;
    private static final double EAT_DIST_SQ = 2.8 * 2.8;
    private static final Map<UUID, BlockPos> TARGETS = new HashMap<>();

    private FoodTrough() {
    }

    private static volatile java.util.List<net.minecraft.world.entity.animal.Animal> PROTOS;
    private static final Map<net.minecraft.world.item.Item, Boolean> ANIMAL_FOOD = new java.util.concurrent.ConcurrentHashMap<>();

    private static java.util.List<net.minecraft.world.entity.animal.Animal> protos(net.minecraft.world.level.Level level) {
        java.util.List<net.minecraft.world.entity.animal.Animal> l = PROTOS;
        if (l != null) return l;
        l = new java.util.ArrayList<>();
        for (net.minecraft.world.entity.EntityType<?> type : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE) {
            try {
                if (type.create(level, net.minecraft.world.entity.EntitySpawnReason.LOAD) instanceof net.minecraft.world.entity.animal.Animal a) l.add(a);
            } catch (Throwable ignored) {
            }
        }
        PROTOS = l;
        return l;
    }

    /** Anything any animal eats or breeds with may go into the trough. */
    public static boolean isFoodItem(ItemStack stack, net.minecraft.world.level.Level level) {
        if (isFoodItem(stack)) return true;
        if (stack.isEmpty() || level == null) return false;
        return ANIMAL_FOOD.computeIfAbsent(stack.getItem(), it -> {
            ItemStack test = new ItemStack(it);
            for (net.minecraft.world.entity.animal.Animal a : protos(level)) {
                try {
                    if (a.isFood(test)) return true;
                } catch (Throwable ignored) {
                }
            }
            return false;
        });
    }

    public static boolean isFoodItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.has(net.minecraft.core.component.DataComponents.FOOD) || stack.is(ItemTags.FISHES)) return true;
        return stack.is(Items.WHEAT) || stack.is(Items.HAY_BLOCK) || stack.is(Items.BONE)
                || stack.is(Items.WHEAT_SEEDS) || stack.is(Items.BEETROOT_SEEDS) || stack.is(Items.MELON_SEEDS)
                || stack.is(Items.PUMPKIN_SEEDS) || stack.is(Items.TORCHFLOWER_SEEDS) || stack.is(Items.SLIME_BALL);
    }

    private static int foodSlot(FoodTroughBlockEntity be, Mob m) {
        for (int i = 0; i < be.getContainerSize(); i++) {
            ItemStack s = be.getItem(i);
            if (!s.isEmpty() && Starvation.isFood(m, s)) return i;
        }
        return -1;
    }

    private static FoodTroughBlockEntity at(ServerLevel level, BlockPos p, Mob m) {
        if (!level.hasChunkAt(p) || !level.getBlockState(p).is(ModBlocks.FOOD_TROUGH)) return null;
        return level.getBlockEntity(p) instanceof FoodTroughBlockEntity be && foodSlot(be, m) >= 0 ? be : null;
    }

    private static Iterable<BlockPos> candidates(ServerLevel level, BlockPos o) {
        Pasture.Region r = Pasture.regionAt(level, o);
        if (r.enclosed()) return r.troughs;
        java.util.List<BlockPos> list = new java.util.ArrayList<>();
        for (BlockPos p : BlockPos.betweenClosed(o.offset(-RANGE, -RANGE_Y, -RANGE), o.offset(RANGE, RANGE_Y, RANGE))) {
            if (level.hasChunkAt(p) && level.getBlockState(p).is(ModBlocks.FOOD_TROUGH)) list.add(p.immutable());
        }
        return list;
    }

    /** Called once per second for every supported animal. */
    public static void tick(ServerLevel level, Mob m) {
        if (!Genetics.supports(m) || !Genetics.isTamed(m) || !m.isAlive() || m.isPassenger() || m.isLeashed()
                || StayPut.staying(m) || !Starvation.hungry(m)) {
            TARGETS.remove(m.getUUID());
            MEALS.remove(m.getUUID());
            MOUTH.remove(m.getUUID());
            return;
        }
        BlockPos target = TARGETS.get(m.getUUID());
        FoodTroughBlockEntity be = target == null ? null : at(level, target, m);
        if (be == null) {
            TARGETS.remove(m.getUUID());
            target = null;
            if ((level.getGameTime() / 20L + m.getId()) % 5L != 0L) return;
            BlockPos o = m.blockPosition();
            double best = Double.MAX_VALUE;
            for (BlockPos p : candidates(level, o)) {
                FoodTroughBlockEntity cand = at(level, p, m);
                if (cand == null) continue;
                double d = p.distSqr(o);
                if (d < best) {
                    best = d;
                    target = p.immutable();
                    be = cand;
                }
            }
            if (be == null) return;
            TARGETS.put(m.getUUID(), target);
        }
        if (m.distanceToSqr(target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5) > EAT_DIST_SQ) {
            m.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.0);
            return;
        }
        eat(level, m, be, target);
    }

    /** Number of bites a hungry animal needs: grows with the animal's size (chicken 1, pig 2, cow 3, panda 4, horse 6). */
    public static int bitesFor(Mob m) {
        double vol = m.getBbWidth() * m.getBbWidth() * m.getBbHeight();
        return Math.max(1, Math.min(6, (int) Math.round(vol * 1.6) + 1));
    }

    private static final Map<UUID, int[]> MEALS = new HashMap<>();
    private static final Map<UUID, BlockPos> MOUTH = new HashMap<>();

    /** Per-tick hook: keep eating animals looking down at the trough. */
    public static void lookTick(Mob m) {
        if (MOUTH.isEmpty()) return;
        BlockPos p = MOUTH.get(m.getUUID());
        if (p != null) m.getLookControl().setLookAt(p.getX() + 0.5, p.getY() + 0.1, p.getZ() + 0.5, 60.0F, 60.0F);
    }

    private static void eat(ServerLevel level, Mob m, FoodTroughBlockEntity be, BlockPos target) {
        int[] meal = MEALS.computeIfAbsent(m.getUUID(), k -> new int[] {bitesFor(m), 0});
        int slot = foodSlot(be, m);
        if (slot < 0) {
            finish(m, meal);
            return;
        }
        m.getNavigation().stop();
        MOUTH.put(m.getUUID(), target);
        ItemStack one = be.getItem(slot).copy();
        one.setCount(1);
        be.getItem(slot).shrink(1);
        be.setChanged();
        meal[1]++;
        m.playSound(net.minecraft.sounds.SoundEvents.GENERIC_EAT.value(), 1.0F, 1.0F);
        net.minecraft.world.phys.Vec3 v = m.getEyePosition().add(m.getViewVector(1.0F).scale(0.45 * Math.max(0.6, m.getBbWidth())));
        level.sendParticles(new net.minecraft.core.particles.ItemParticleOption(net.minecraft.core.particles.ParticleTypes.ITEM, one.getItem()),
                v.x, v.y - 0.1, v.z, 6, 0.12, 0.08, 0.12, 0.04);
        if (m instanceof net.minecraft.world.entity.animal.sheep.Sheep) level.broadcastEntityEvent(m, (byte) 10);
        if (meal[1] >= meal[0]) finish(m, meal);
    }

    private static void finish(Mob m, int[] meal) {
        MEALS.remove(m.getUUID());
        MOUTH.remove(m.getUUID());
        TARGETS.remove(m.getUUID());
        // Enough eaten (or at least half of a big meal when the trough ran dry) takes the edge off.
        if (meal[1] >= meal[0] || meal[1] * 2 >= meal[0]) {
            Starvation.fed(m);
            com.iiampanda.icbreed.taming.TamingLogic.onFed(m, null);
        }
    }
}
