package com.iiampanda.icbreed.mixin.client;

import java.util.List;
import java.util.Map;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.Mutable;

@Mixin(ModelPart.class)
public interface ModelPartAccessor {
    @Accessor("cubes")
    List<ModelPart.Cube> icbreed$cubes();

    @Accessor("children")
    Map<String, ModelPart> icbreed$children();

    @Mutable
    @Accessor("children")
    void icbreed$setChildren(Map<String, ModelPart> children);
}
