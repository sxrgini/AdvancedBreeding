package com.iiampanda.icbreed.mixin.client;

import com.iiampanda.icbreed.client.LyingPose;
import com.iiampanda.icbreed.traits.Shelter;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** After every model has posed itself, fold lying animals onto the ground. */
@Mixin(Model.class)
public abstract class ModelLyingMixin {
    @Inject(method = "setupAnim(Ljava/lang/Object;)V", at = @At("TAIL"))
    private void icbreed$lying(Object state, CallbackInfo ci) {
        if (state instanceof LivingEntityRenderState s) {
            boolean sleeping = s.pose == Shelter.SLEEP && !s.isUpsideDown;
            boolean lying = (s.pose == Shelter.LYING || s.pose == Shelter.SLEEP) && !s.isUpsideDown;
            if (lying && s.entityType != null && !LyingPose.nativePose(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(s.entityType).getPath())) {
                LyingPose.apply(((Model<?>) (Object) this).root(), s.ageInTicks);
            }
            com.iiampanda.icbreed.client.EyesClosed.update(((Model<?>) (Object) this).root(), s, sleeping);
        }
    }
}
