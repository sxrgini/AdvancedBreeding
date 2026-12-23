package com.iiampanda.icbreed.mixin.client;

import com.iiampanda.icbreed.traits.Shelter;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.MushroomCowMushroomLayer;
import net.minecraft.client.renderer.entity.state.MushroomCowRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The mushrooms ride on the back: lower them with the body when the mooshroom lies down. */
@Mixin(MushroomCowMushroomLayer.class)
public abstract class MushroomLyingMixin {
    private static float icbreed$drop(MushroomCowRenderState state) {
        boolean lying = (state.pose == Shelter.LYING || state.pose == Shelter.SLEEP) && !state.isUpsideDown;
        return lying ? 12.0F * 0.72F / 16.0F : 0.0F;
    }

    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/MushroomCowRenderState;FF)V", at = @At("HEAD"))
    private void icbreed$lowerIn(PoseStack poseStack, SubmitNodeCollector collector, int light, MushroomCowRenderState state, float yRot, float xRot, CallbackInfo ci) {
        float drop = icbreed$drop(state);
        if (drop != 0.0F) {
            poseStack.pushPose();
            poseStack.translate(0.0F, drop, 0.0F);
        }
    }

    @Inject(method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/MushroomCowRenderState;FF)V", at = @At("RETURN"))
    private void icbreed$lowerOut(PoseStack poseStack, SubmitNodeCollector collector, int light, MushroomCowRenderState state, float yRot, float xRot, CallbackInfo ci) {
        if (icbreed$drop(state) != 0.0F) poseStack.popPose();
    }
}
