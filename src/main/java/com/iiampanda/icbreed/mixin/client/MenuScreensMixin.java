package com.iiampanda.icbreed.mixin.client;

import com.iiampanda.icbreed.block.ModBlocks;
import com.iiampanda.icbreed.client.TroughScreen;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.world.inventory.MenuType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MenuScreens.class)
public abstract class MenuScreensMixin {
    @SuppressWarnings({"unchecked", "rawtypes"})
    @Inject(method = "getConstructor", at = @At("HEAD"), cancellable = true)
    private static void icbreed$troughScreen(MenuType type, CallbackInfoReturnable cir) {
        if (type == ModBlocks.TROUGH_MENU) {
            cir.setReturnValue((MenuScreens.ScreenConstructor) (net.minecraft.world.inventory.AbstractContainerMenu m, net.minecraft.world.entity.player.Inventory inv, net.minecraft.network.chat.Component t) -> new TroughScreen((com.iiampanda.icbreed.block.TroughMenu) m, inv, t));
        }
    }
}
