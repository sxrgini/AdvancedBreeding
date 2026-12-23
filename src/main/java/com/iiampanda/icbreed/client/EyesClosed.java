package com.iiampanda.icbreed.client;

import com.iiampanda.icbreed.mixin.client.ModelPartAccessor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;

/**
 * Closed eyes for resting animals: a flat quad, textured with the animal's own pupil pixel, is laid
 * over each eye on the front of the head. The quads are added to the head model once and only shown
 * while the animal is lying down.
 */
public final class EyesClosed {
    private EyesClosed() {
    }

    /** cube = head box (w,h,d); face = which side of it the eyes are on; fu/fv = texel of that face's top-left; pu/pv = lid texel; rects = eye texel rects. */
    private record Spec(String type, float cw, float ch, float cd, char face, int fu, int fv, int pu, int pv, int tw, int th, int nth, int[][] rects) {
    }

    private static final List<Spec> SPECS = List.of(
            new Spec("pig", 8,8,8, 'N', 8,8, 11,11, 64,32, 0, new int[][] {{8, 11, 2, 1}, {14, 11, 2, 1}}),
            new Spec("cow", 8,8,6, 'N', 6,6, 6,11, 64,32, 0, new int[][] {{6, 8, 2, 2}, {12, 8, 2, 2}}),
            new Spec("mooshroom", 8,8,6, 'N', 6,6, 6,11, 64,32, 0, new int[][] {{6, 8, 2, 2}, {12, 8, 2, 2}}),
            new Spec("sheep", 6,6,8, 'N', 8,8, 8,11, 64,32, 0, new int[][] {{8, 10, 2, 1}, {12, 10, 2, 1}}),
            new Spec("chicken", 4,6,3, 'N', 3,3, 3,7, 64,32, 0, new int[][] {{3, 4, 2, 1}, {5, 4, 2, 1}}),
            new Spec("wolf", 6,6,4, 'N', 4,4, 5,7, 64,32, 0, new int[][] {{4, 6, 2, 1}, {8, 6, 2, 1}}),
            new Spec("fox", 8,6,6, 'N', 7,11, 8,13, 48,32, 0, new int[][] {{7, 14, 2, 1}, {13, 14, 2, 1}}),
            new Spec("rabbit", 5,4,5, 'N', 37,5, 39,6, 64,32, 0, new int[][] {{38, 5, 1, 2}, {40, 5, 1, 2}}),
            new Spec("llama", 4,4,9, 'N', 9,9, 10,11, 128,64, 0, new int[][] {{9, 10, 2, 1}, {11, 10, 2, 1}}),
            new Spec("trader_llama", 4,4,9, 'N', 9,9, 10,11, 128,64, 0, new int[][] {{9, 10, 2, 1}, {11, 10, 2, 1}}),
            new Spec("horse", 6,5,7, 'W', 0,20, 2,22, 64,64, 0, new int[][] {{3,21,2,1}}),
            new Spec("mule", 6,5,7, 'W', 0,20, 2,22, 64,64, 0, new int[][] {{3,21,2,1}}),
            new Spec("horse", 6,5,7, 'E', 13,20, 2,22, 64,64, 0, new int[][] {{15,21,2,1}}),
            new Spec("mule", 6,5,7, 'E', 13,20, 2,22, 64,64, 0, new int[][] {{15,21,2,1}}),
            new Spec("skeleton_horse", 6,5,7, 'W', 0,20, 2,20, 64,64, 0, new int[][] {{3,21,2,1}}),
            new Spec("skeleton_horse", 6,5,7, 'E', 13,20, 2,20, 64,64, 0, new int[][] {{15,21,2,1}}),
            new Spec("zombie_horse", 6,5,7, 'W', 0,20, 2,22, 64,64, 0, new int[][] {{3,21,2,1}}),
            new Spec("zombie_horse", 6,5,7, 'E', 13,20, 2,22, 64,64, 0, new int[][] {{15,21,2,1}}),
            new Spec("donkey", 6,5,7, 'W', 0,20, 2,22, 64,64, 0, new int[][] {{3,21,2,1}}),
            new Spec("donkey", 6,5,7, 'E', 13,20, 2,22, 64,64, 0, new int[][] {{15,21,2,1}}),
            new Spec("cat", 5,4,5, 'N', 5,5, 5,7, 64,32, 0, new int[][] {{5,6,2,1},{8,6,2,1}}),
            new Spec("ocelot", 5,4,5, 'N', 5,5, 5,7, 64,32, 0, new int[][] {{5,6,2,1},{8,6,2,1}}),
            new Spec("goat", 5,7,10, 'W', 34,56, 36,59, 64,64, 0, new int[][] {{37,58,1,2}}),
            new Spec("goat", 5,7,10, 'E', 49,56, 36,59, 64,64, 0, new int[][] {{55,58,1,2}}),
            new Spec("panda", 13,10,9, 'N', 9,15, 12,18, 64,64, 0, new int[][] {{11,19,2,1},{18,19,2,1}}),
            new Spec("polar_bear", 7,7,7, 'N', 7,7, 8,9, 128,64, 0, new int[][] {{8,10,2,1},{11,10,2,1}}),
            new Spec("camel", 5,5,6, 'W', 50,6, 51,8, 128,128, 0, new int[][] {{52,8,1,2}}),
            new Spec("camel", 5,5,6, 'E', 61,6, 51,8, 128,128, 0, new int[][] {{64,8,1,2}}),
            new Spec("sniffer", 13,18,11, 'W', 8,26, 14,32, 192,192, 0, new int[][] {{13,31,4,1}}),
            new Spec("sniffer", 13,18,11, 'E', 32,26, 14,32, 192,192, 0, new int[][] {{34,31,4,1}}),
            new Spec("armadillo", 3,5,2, 'W', 43,17, 43,19, 64,64, 0, new int[][] {{44,19,1,1}}),
            new Spec("armadillo", 3,5,2, 'E', 48,17, 43,19, 64,64, 0, new int[][] {{48,19,1,1}}),
            new Spec("turtle", 6,5,6, 'N', 9,6, 11,8, 128,64, 0, new int[][] {{10,8,1,1},{13,8,1,1}}),
            new Spec("axolotl", 8,5,5, 'N', 5,6, 6,9, 64,64, 0, new int[][] {{5,8,1,1},{12,8,1,1}}),
            new Spec("axolotl", 8,5,5, 'W', 0,6, 6,9, 64,64, 0, new int[][] {{4,8,1,1}}),
            new Spec("axolotl", 8,5,5, 'E', 13,6, 6,9, 64,64, 0, new int[][] {{13,8,1,1}}),
            new Spec("frog", 3,2,3, 'N', 3,3, 3,3, 48,48, 0, new int[][] {{3,3,3,2}}),
            new Spec("frog", 3,2,3, 'N', 3,8, 3,8, 48,48, 1, new int[][] {{3,8,3,2}}),
            new Spec("bee", 7,7,10, 'N', 10,10, 13,11, 64,64, 0, new int[][] {{11,11,1,1},{15,11,1,1}}),
            new Spec("parrot", 2,3,2, 'W', 2,4, 4,5, 32,32, 0, new int[][] {{3,4,1,1}}),
            new Spec("parrot", 2,3,2, 'E', 6,4, 4,5, 32,32, 0, new int[][] {{6,4,1,1}}));

    private static final Map<Object, List<ModelPart>> CACHE = new WeakHashMap<>();

    private static Map<String, ModelPart> kids(ModelPart p) {
        return ((ModelPartAccessor) (Object) p).icbreed$children();
    }

    private static List<ModelPart.Cube> cubes(ModelPart p) {
        return ((ModelPartAccessor) (Object) p).icbreed$cubes();
    }

    private static boolean near(float a, float b) {
        return Math.abs(a - b) < 0.2f;
    }

    private static void collect(ModelPart p, Spec s, List<Object[]> out) {
        for (ModelPart.Cube c : cubes(p)) {
            if (near(c.maxX - c.minX, s.cw) && near(c.maxY - c.minY, s.ch) && near(c.maxZ - c.minZ, s.cd)) out.add(new Object[] {p, c});
        }
        for (ModelPart k : kids(p).values()) collect(k, s, out);
    }

    private static List<ModelPart> make(List<ModelPart> roots, List<Spec> specs) {
        List<ModelPart> out = new ArrayList<>();
        Map<ModelPart, Map<String, ModelPart>> maps = new java.util.IdentityHashMap<>();
        int i = 0;
        for (Spec spec : specs) {
            List<Object[]> hits = new ArrayList<>();
            for (ModelPart r : roots) {
                collect(r, spec, hits);
                if (hits.size() > spec.nth) break;
                hits.clear();
            }
            if (hits.size() <= spec.nth) continue;
            ModelPart owner = (ModelPart) hits.get(spec.nth)[0];
            ModelPart.Cube cube = (ModelPart.Cube) hits.get(spec.nth)[1];
            Map<String, ModelPart> kids = maps.computeIfAbsent(owner, o -> new HashMap<>(kids(o)));
            for (int[] r : spec.rects) {
                ModelPart.Cube quad = new ModelPart.Cube(spec.pu, spec.pv, -0.5f, -0.5f, 0.0f, 1.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, false,
                        spec.tw, spec.th, Set.of(Direction.NORTH));
                ModelPart eye = new ModelPart(List.of(quad), new HashMap<>());
                float tx = r[0] + r[2] / 2.0f;
                float ty = r[1] + r[3] / 2.0f;
                eye.y = cube.minY + (ty - spec.fv);
                if (spec.face == 'E') {
                    eye.x = cube.maxX + 0.08f;
                    eye.z = cube.minZ + (tx - spec.fu);
                    eye.yRot = -(float) (Math.PI / 2.0);
                } else if (spec.face == 'W') {
                    eye.x = cube.minX - 0.08f;
                    eye.z = cube.maxZ - (tx - spec.fu);
                    eye.yRot = (float) (Math.PI / 2.0);
                } else {
                    eye.x = cube.maxX - (tx - spec.fu);
                    eye.z = cube.minZ - 0.08f;
                }
                eye.xScale = r[2];
                eye.yScale = r[3];
                eye.visible = false;
                kids.put("icbreed_eye_" + i++, eye);
                out.add(eye);
            }
        }
        for (Map.Entry<ModelPart, Map<String, ModelPart>> e : maps.entrySet()) ((ModelPartAccessor) (Object) e.getKey()).icbreed$setChildren(e.getValue());
        return out;
    }

    private static List<ModelPart> build(Object model, LivingEntity entity) {
        String type = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath();
        List<Spec> specs = new ArrayList<>();
        for (Spec s : SPECS) if (s.type.equals(type)) specs.add(s);
        if (specs.isEmpty()) return new ArrayList<>();
        List<ModelPart> roots = new ArrayList<>();
        for (ModelPart top : LyingPose.topLevel(model)) roots.add(top);
        return make(roots, specs);
    }

    public static void update(Object model, LivingEntity entity, boolean lying) {
        List<ModelPart> eyes = CACHE.get(model);
        if (eyes == null) {
            if (!lying) return;
            eyes = build(model, entity);
            CACHE.put(model, eyes);
        }
        for (ModelPart p : eyes) p.visible = lying;
    }
}
