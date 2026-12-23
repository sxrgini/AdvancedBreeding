package com.iiampanda.icbreed.mixin.client;

import com.iiampanda.icbreed.client.LyingPose;
import com.iiampanda.icbreed.traits.Shelter;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Folds lying animals onto the ground (see LyingPose). */
@Mixin(LivingEntityRenderer.class)
public abstract class LyingRendererMixin {
    @Shadow
    protected EntityModel model;

    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/EntityModel;setupAnim(Lnet/minecraft/world/entity/Entity;FFFFF)V", shift = At.Shift.AFTER))
    private void icbreed$lyingApply(LivingEntity entity, float yaw, float partial, PoseStack poseStack, MultiBufferSource buffer, int light, CallbackInfo ci) {
        boolean lying = (entity.getPose() == Shelter.LYING || entity.getPose() == Shelter.SLEEP) && !entity.isPassenger();
        boolean sleeping = entity.getPose() == Shelter.SLEEP && !entity.isPassenger();
        if (lying && !LyingPose.nativePose(net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getPath())) {
            LyingPose.apply(this.model, poseStack, entity.tickCount + partial);
        }
        com.iiampanda.icbreed.client.EyesClosed.update(this.model, entity, sleeping);
    }

    @Inject(method = "render(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
            at = @At("RETURN"))
    private void icbreed$lyingUndo(LivingEntity entity, float yaw, float partial, PoseStack poseStack, MultiBufferSource buffer, int light, CallbackInfo ci) {
        LyingPose.undo();
    }
}
