package com.iiampanda.icbreed.traits;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.iiampanda.icbreed.IcBreedConfig;
import com.iiampanda.icbreed.block.ModBlocks;
import com.iiampanda.icbreed.genetics.Genetics;
import com.iiampanda.icbreed.taming.TamingLogic;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.animal.Animal;

/** Tamed animals go indoors at night and in the rain, and sleep on a Hay Bed. */
public final class Shelter {
    /** Marker pose the client renders as lying down (no animal uses it naturally). */
    public static final Pose LYING = Pose.SPIN_ATTACK;
    /** Marks a really sleeping animal (shown with closed eyes); folds like LYING. */
    public static final Pose SLEEP = Pose.DIGGING;
    public static final String TAG = "advbreeding_sleeping";
    private static final Map<UUID, BlockPos> TARGETS = new HashMap<>();

    private Shelter() {
    }

    public static boolean sleeping(net.minecraft.world.entity.Entity e) {
        return e.entityTags().contains(TAG);
    }

    private static boolean night(ServerLevel level) {
        long t = level.getDefaultClockTime() % 24000L;
        return t >= 13000L && t < 23000L;
    }

    private static boolean busy(Mob m) {
        if (m instanceof Animal a && a.isInLove()) return true;
        if (m.hurtTime > 0 || (m.getLastHurtByMob() != null && m.tickCount - m.getLastHurtByMobTimestamp() < 200)) return true;
        return m.isPassenger() || m.isLeashed() || StayPut.staying(m) || m.isVehicle();
    }

    private static boolean disturbed(ServerLevel level, Mob m) {
        if (busy(m) || Starvation.hungryBase(m)) return true;
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || p.isShiftKeyDown()) continue;
            if (p.distanceToSqr(m) < 3.5 * 3.5) return true;
        }
        return !level.getEntitiesOfClass(net.minecraft.world.entity.monster.Monster.class, m.getBoundingBox().inflate(8.0)).isEmpty();
    }

    public static void wake(Mob m) {
        m.removeTag(TAG);
        m.setPose(StayPut.staying(m) && !(m instanceof net.minecraft.world.entity.TamableAnimal) ? LYING : Pose.STANDING);
        m.setNoAi(false);
    }

    private static boolean roofedHere(ServerLevel level, Mob m) {
        Pasture.Region r = Pasture.regionAt(level, m.blockPosition());
        if (r.enclosed()) return r.roofed.contains(m.blockPosition());
        BlockPos p = m.blockPosition();
        for (int i = 1; i <= 6; i++) {
            if (!level.getBlockState(p.above(i)).getCollisionShape(level, p.above(i)).isEmpty()) return true;
        }
        return false;
    }

    private static BlockPos nearest(List<BlockPos> list, Mob m) {
        BlockPos best = null;
        double bd = Double.MAX_VALUE;
        for (BlockPos p : list) {
            double d = p.distSqr(m.blockPosition());
            if (d < bd) {
                bd = d;
                best = p;
            }
        }
        return best;
    }

    private static BlockPos findBed(ServerLevel level, Mob m, Pasture.Region r) {
        BlockPos best = null;
        double bd = Double.MAX_VALUE;
        Iterable<BlockPos> scan = r.enclosed() ? r.tiles : BlockPos.betweenClosed(m.blockPosition().offset(-12, -3, -12), m.blockPosition().offset(12, 3, 12));
        for (BlockPos p : scan) {
            if (!level.hasChunkAt(p) || !level.getBlockState(p).is(ModBlocks.HAY_CARPET)) continue;
            if (!TamingLogic.square(level, p.getX(), p.getY(), p.getZ(), ModBlocks.HAY_CARPET)) continue;
            double d = p.distSqr(m.blockPosition());
            if (d < bd) {
                bd = d;
                best = p.immutable();
            }
        }
        return best;
    }

    /** A walkable tile beside the bed square that is closest to the animal (carpets are awkward path targets). */
    private static BlockPos approach(ServerLevel level, Mob m, BlockPos bed) {
        BlockPos best = bed;
        double bd = Double.MAX_VALUE;
        for (int dx = -1; dx <= 2; dx++) {
            for (int dz = -1; dz <= 2; dz++) {
                if (dx >= 0 && dx <= 1 && dz >= 0 && dz <= 1) continue;
                BlockPos p = bed.offset(dx, 0, dz);
                if (!level.hasChunkAt(p) || !level.getBlockState(p).getCollisionShape(level, p).isEmpty()) continue;
                if (level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty()) continue;
                double d = p.distSqr(m.blockPosition());
                if (d < bd) {
                    bd = d;
                    best = p;
                }
            }
        }
        return best;
    }

    private static BlockPos findShelter(ServerLevel level, Mob m, Pasture.Region r) {
        if (r.enclosed()) return nearest(r.roofed, m);
        BlockPos o = m.blockPosition();
        BlockPos best = null;
        double bd = Double.MAX_VALUE;
        for (int dx = -10; dx <= 10; dx++) {
            for (int dz = -10; dz <= 10; dz++) {
                BlockPos p = o.offset(dx, 0, dz);
                if (!level.hasChunkAt(p) || !level.getBlockState(p).getCollisionShape(level, p).isEmpty()) continue;
                if (level.getBlockState(p.below()).getCollisionShape(level, p.below()).isEmpty()) continue;
                boolean roof = false;
                for (int i = 1; i <= 6 && !roof; i++) roof = !level.getBlockState(p.above(i)).getCollisionShape(level, p.above(i)).isEmpty();
                if (!roof) continue;
                double d = p.distSqr(o);
                if (d < bd) {
                    bd = d;
                    best = p;
                }
            }
        }
        return best;
    }

    private static void sleep(Mob m, BlockPos bed) {
        m.addTag(TAG);
        m.getNavigation().stop();
        m.setNoAi(true);
        m.setPos(bed.getX() + 1.0, bed.getY() + 0.0625, bed.getZ() + 1.0);
        m.setPose(SLEEP);
    }

    /** Called once per second for every supported animal. */
    public static void tick(ServerLevel level, Mob m) {
        boolean asleep = sleeping(m);
        if (!IcBreedConfig.get().sleepAndShelter) {
            if (asleep) wake(m);
            return;
        }
        if (!Genetics.supports(m) || !Genetics.isTamed(m) || !m.isAlive()) {
            if (asleep) wake(m);
            return;
        }
        boolean night = night(level);
        boolean rain = level.isRaining();
        if (asleep) {
            if (!night || disturbed(level, m)) wake(m);
            else if (m.getPose() != SLEEP) m.setPose(SLEEP);
            return;
        }
        if (!night && !rain) {
            TARGETS.remove(m.getUUID());
            return;
        }
        if (busy(m) || Starvation.hungryBase(m)) return;
        Pasture.Region r = Pasture.regionAt(level, m.blockPosition());
        if (night) {
            BlockPos bed = findBed(level, m, r);
            if (bed != null) {
                BlockPos stand = approach(level, m, bed);
                if (m.distanceToSqr(bed.getX() + 1.0, bed.getY(), bed.getZ() + 1.0) <= 9.0 || m.blockPosition().equals(stand)) {
                    if (!disturbed(level, m)) sleep(m, bed);
                } else {
                    m.getNavigation().moveTo(stand.getX() + 0.5, stand.getY(), stand.getZ() + 0.5, 1.0);
                }
                return;
            }
        }
        if (roofedHere(level, m)) return;
        BlockPos target = TARGETS.get(m.getUUID());
        if (target == null || (level.getGameTime() / 20L + m.getId()) % 10L == 0L) {
            target = findShelter(level, m, r);
            if (target == null) return;
            TARGETS.put(m.getUUID(), target);
        }
        m.getNavigation().moveTo(target.getX() + 0.5, target.getY(), target.getZ() + 0.5, 1.0);
    }
}
