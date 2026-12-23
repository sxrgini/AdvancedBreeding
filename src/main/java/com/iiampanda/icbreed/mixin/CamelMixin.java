package com.iiampanda.icbreed.mixin;

import com.iiampanda.icbreed.traits.Shelter;
import net.minecraft.world.entity.animal.camel.Camel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Resting camels use their own sitting pose (client side animation state only). */
@Mixin(Camel.class)
public abstract class CamelMixin {
    @Inject(method = "setupAnimationStates", at = @At("TAIL"))
    private void icbreed$sitDown(CallbackInfo ci) {
        Camel self = (Camel) (Object) this;
        if (self.getPose() == Shelter.LYING || self.getPose() == Shelter.SLEEP) {
            self.idleAnimationState.stop();
            self.sitAnimationState.stop();
            self.sitUpAnimationState.stop();
            self.dashAnimationState.stop();
            self.sitPoseAnimationState.startIfStopped(self.tickCount);
        }
    }
}
