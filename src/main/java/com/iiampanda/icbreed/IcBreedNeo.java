package com.iiampanda.icbreed;

import com.iiampanda.icbreed.platform.AttachmentRegistry;
import com.iiampanda.icbreed.platform.Net;
import com.iiampanda.icbreed.platform.NeoHooks;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(IcBreed.MOD_ID)
public final class IcBreedNeo {
    public IcBreedNeo(IEventBus modBus) {
        NeoHooks.init();
        new IcBreed().onInitialize();
        AttachmentRegistry.bind(modBus);
        modBus.addListener(Net::onRegister);
        modBus.addListener(IcBreedNeo::onRegister);
        modBus.addListener((net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == net.minecraft.world.item.CreativeModeTabs.FUNCTIONAL_BLOCKS) {
                e.accept(com.iiampanda.icbreed.block.ModBlocks.FOOD_TROUGH_ITEM);
                e.accept(com.iiampanda.icbreed.block.ModBlocks.HAY_CARPET_ITEM);
            }
        });
    }

    private static void onRegister(RegisterEvent event) {
        if (event.getRegistryKey().equals(Registries.BLOCK)) com.iiampanda.icbreed.block.ModBlocks.init();
        if (event.getRegistryKey().equals(Registries.FROG_VARIANT)) IcBreed.registerFrogVariants();
    }
}
