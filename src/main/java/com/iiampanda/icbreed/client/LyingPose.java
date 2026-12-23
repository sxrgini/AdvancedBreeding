package com.iiampanda.icbreed.client;

import com.iiampanda.icbreed.mixin.client.ModelPartAccessor;
import com.mojang.blaze3d.vertex.PoseStack;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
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
    private static final Map<Class<?>, List<Field>> FIELDS = new HashMap<>();
    private static final List<Runnable> UNDO = new ArrayList<>();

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

    private static float volume(ModelPart p) {
        float v = 0;
        for (ModelPart.Cube c : cubes(p)) v += (c.maxX - c.minX) * (c.maxY - c.minY) * (c.maxZ - c.minZ);
        return v;
    }

    private static void descendants(ModelPart p, List<ModelPart> out) {
        for (ModelPart c : kids(p).values()) {
            out.add(c);
            descendants(c, out);
        }
    }

    static List<ModelPart> topLevel(Object model) {
        List<ModelPart> all = new ArrayList<>();
        for (Class<?> c = model.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
            List<Field> fs = FIELDS.computeIfAbsent(c, k -> {
                List<Field> l = new ArrayList<>();
                for (Field f : k.getDeclaredFields()) {
                    if (f.getType() == ModelPart.class && !java.lang.reflect.Modifier.isStatic(f.getModifiers())) {
                        try {
                            f.setAccessible(true);
                            l.add(f);
                        } catch (RuntimeException ignored) {
                        }
                    }
                }
                return l;
            });
            for (Field f : fs) {
                try {
                    ModelPart p = (ModelPart) f.get(model);
                    if (p != null && !all.contains(p)) all.add(p);
                } catch (IllegalAccessException ignored) {
                }
            }
        }
        List<ModelPart> nested = new ArrayList<>();
        for (ModelPart p : all) descendants(p, nested);
        List<ModelPart> top = new ArrayList<>();
        for (ModelPart p : all) if (!nested.contains(p)) top.add(p);
        if (top.size() == 1 && cubes(top.get(0)).isEmpty()) {
            top = new ArrayList<>(kids(top.get(0)).values());
        }
        return top;
    }

    public static void undo() {
        if (UNDO.isEmpty()) return;
        for (Runnable r : UNDO) r.run();
        UNDO.clear();
    }


    /** Models that have their own sitting/curled-up animation; the generic fold would only make them clip. */
    public static boolean nativePose(String entityPath) {
        return entityPath.equals("armadillo") || entityPath.equals("camel") || entityPath.equals("camel_husk");
    }

    public static void apply(Object model, PoseStack poseStack, float age) {
        List<ModelPart> top = topLevel(model);
        float lowest = -1.0E9f;
        List<ModelPart> flat = new ArrayList<>();
        for (ModelPart p : top) {
            if (cubes(p).isEmpty() || Math.abs(p.xRot) > 0.2f || Math.abs(p.zRot) > 0.2f) continue;
            flat.add(p);
            lowest = Math.max(lowest, bottom(p));
        }
        List<ModelPart> legs = new ArrayList<>();
        float leg = 0;
        for (ModelPart p : flat) {
            float h = height(p);
            if (bottom(p) >= lowest - 0.6f && h >= 1.0f) {
                legs.add(p);
                leg = Math.max(leg, h);
            }
        }
        if (legs.size() < 2) return;
        poseStack.translate(0.0, leg * 0.72f / 16.0f, 0.0);
        for (ModelPart p : legs) {
            final ModelPart q = p;
            final float old = q.yScale;
            q.yScale = old * 0.28f;
            UNDO.add(() -> q.yScale = old);
        }
        ModelPart body = null;
        float best = 0;
        for (ModelPart p : top) {
            if (legs.contains(p)) continue;
            float v = volume(p);
            if (v > best) {
                best = v;
                body = p;
            }
        }
        if (body != null) {
            final ModelPart b = body;
            final float ox = b.xScale, oy = b.yScale, oz = b.zScale;
            float k = 1.0f + 0.012f * (float) Math.sin(age * 0.11f);
            b.xScale = ox * k;
            b.yScale = oy * k;
            b.zScale = oz * k;
            UNDO.add(() -> {
                b.xScale = ox;
                b.yScale = oy;
                b.zScale = oz;
            });
        }
    }
}
