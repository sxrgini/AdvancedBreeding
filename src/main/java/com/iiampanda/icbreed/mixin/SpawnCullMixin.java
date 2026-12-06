package com.iiampanda.icbreed.mixin;

import com.iiampanda.icbreed.traits.Cull;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Thinned natural spawns never enter the world (instead of being discarded after they joined it). */
@Mixin({ServerLevel.class, WorldGenRegion.class})
public abstract class SpawnCullMixin {
    @Inject(method = "addFreshEntity", at = @At("HEAD"), cancellable = true)
    private void icbreed$skipThinned(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        if (Cull.marked(entity)) cir.setReturnValue(false);
    }
}
