package com.iiampanda.icbreed.client;

import com.iiampanda.icbreed.mixin.client.ModelPartAccessor;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;

/**
 * Generic "lying down" pose for any legged model. Works on geometry instead of part names: the parts
 * that reach the ground without being rotated are the legs. They are folded up under the belly and the
 * whole model is lowered until the belly rests on the ground, like a cow, horse or sheep lying down
 * with their legs tucked in. The biggest part (the body) gently breathes.
 */
public final class LyingPose {
    private LyingPose() {
    }

    private static Map<String, ModelPart> kids(ModelPart p) {
        return ((ModelPartAccessor) (Object) p).icbreed$children();
    }

    private static List<ModelPart.Cube> cubes(ModelPart p) {
        return ((ModelPartAccessor) (Object) p).icbreed$cubes();
    }

    private static float bottom(ModelPart p) {
        float b = -1.0E9f;
        for (ModelPart.Cube c : cubes(p)) b = Math.max(b, c.maxY);
        return b == -1.0E9f ? b : p.y + b;
    }

    private static float height(ModelPart p) {
        float lo = 1.0E9f, hi = -1.0E9f;
        for (ModelPart.Cube c : cubes(p)) {
            lo = Math.min(lo, c.minY);
            hi = Math.max(hi, c.maxY);
        }
        return hi - lo;
    }

    private static float minY(ModelPart p) {
        float lo = 1.0E9f;
        for (ModelPart.Cube c : cubes(p)) lo = Math.min(lo, c.minY);
        return lo == 1.0E9f ? 0.0f : lo;
    }

    private static float volume(ModelPart p) {
        float v = 0;
        for (ModelPart.Cube c : cubes(p)) v += (c.maxX - c.minX) * (c.maxY - c.minY) * (c.maxZ - c.minZ);
        return v;
    }


    /** Models that have their own sitting/curled-up animation; the generic fold would only make them clip. */
    public static boolean nativePose(String entityPath) {
        return entityPath.equals("armadillo") || entityPath.equals("camel") || entityPath.equals("camel_husk");
    }

    public static void apply(ModelPart root, float age) {
        ModelPart top = root;
        while (kids(top).size() == 1 && cubes(top).isEmpty()) top = kids(top).values().iterator().next();
        float lowest = -1.0E9f;
        List<ModelPart> flat = new ArrayList<>();
        for (ModelPart p : kids(top).values()) {
            if (cubes(p).isEmpty() || Math.abs(p.xRot) > 0.2f || Math.abs(p.zRot) > 0.2f) continue;
            flat.add(p);
            lowest = Math.max(lowest, bottom(p));
        }
        List<ModelPart> legs = new ArrayList<>();
        float leg = 0;
        for (ModelPart p : flat) {
            float h = height(p);
            // Layer models (wool, armor) often have shorter legs than the body they sit on: measure to the ground instead.
            if (bottom(p) < 23.0f) h = Math.max(h, 24.0f - (p.y + minY(p)));
            if (bottom(p) >= lowest - 0.6f && h >= 1.0f) {
                legs.add(p);
                leg = Math.max(leg, h);
            }
        }
        if (legs.size() < 2) return;
        root.y += leg * 0.72f;
        for (ModelPart p : legs) p.yScale *= 0.28f;
        ModelPart body = null;
        float best = 0;
        for (ModelPart p : kids(top).values()) {
            if (legs.contains(p)) continue;
            float v = volume(p);
            if (v > best) {
                best = v;
                body = p;
            }
        }
        if (body != null) {
            float k = 1.0f + 0.012f * (float) Math.sin(age * 0.11f);
            body.xScale *= k;
            body.yScale *= k;
            body.zScale *= k;
        }
    }
}
