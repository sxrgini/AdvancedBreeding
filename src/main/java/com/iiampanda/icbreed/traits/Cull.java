package com.iiampanda.icbreed.traits;

import com.iiampanda.icbreed.genetics.Genetics;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

/**
 * Natural-spawn thinning. Marked animals are stopped before they are added to the world. Animals that were
 * already saved with the mark (older versions) are removed on the next server tick, never while they are
 * still being added, which used to leave ghost animals on clients.
 */
public final class Cull {
    private static final List<Mob> LATER = new ArrayList<>();

    private Cull() {
    }

    public static boolean marked(Entity e) {
        return e instanceof Mob mob && com.iiampanda.icbreed.platform.Att.has(mob, Genetics.CULL) && !mob.isLeashed() && !mob.hasCustomName();
    }

    public static void queue(Mob mob) {
        synchronized (LATER) {
            LATER.add(mob);
        }
    }

    public static void tick(MinecraftServer server) {
        List<Mob> now;
        synchronized (LATER) {
            if (LATER.isEmpty()) return;
            now = new ArrayList<>(LATER);
            LATER.clear();
        }
        for (Mob mob : now) {
            if (!mob.isRemoved() && marked(mob)) mob.discard();
        }
    }
}
