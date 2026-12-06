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
        if (state instanceof LivingEntityRenderState s && s.pose == Shelter.LYING && !s.isUpsideDown) {
            LyingPose.apply(((Model<?>) (Object) this).root(), s.ageInTicks);
        }
    }
}
