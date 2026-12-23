package com.iiampanda.icbreed;

import com.iiampanda.icbreed.platform.AttSync;
import com.iiampanda.icbreed.platform.ForgeHooks;
import com.iiampanda.icbreed.platform.Net;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(IcBreed.MOD_ID)
public final class IcBreedForge {
    public IcBreedForge() {
        FMLJavaModLoadingContext.get().getModEventBus().addListener(com.iiampanda.icbreed.block.ModBlocks::register);
        FMLJavaModLoadingContext.get().getModEventBus().addListener((net.minecraftforge.event.BuildCreativeModeTabContentsEvent e) -> {
            if (e.getTabKey() == net.minecraft.world.item.CreativeModeTabs.FUNCTIONAL_BLOCKS) {
                e.accept(com.iiampanda.icbreed.block.ModBlocks.FOOD_TROUGH_ITEM);
                e.accept(com.iiampanda.icbreed.block.ModBlocks.HAY_CARPET_ITEM);
            }
        });
        FMLJavaModLoadingContext.get().getModEventBus().addListener((net.minecraftforge.registries.RegisterEvent e) -> {
            if (e.getRegistryKey().equals(net.minecraft.core.registries.Registries.FROG_VARIANT)) IcBreed.registerFrogVariants();
        });
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent e) -> {
            if (!(e.getEntity() instanceof net.minecraft.server.level.ServerPlayer sp)) return;
            if (!net.minecraftforge.fml.ModList.get().isLoaded("patchouli")) return;
            net.minecraft.nbt.CompoundTag data = sp.getPersistentData();
            net.minecraft.nbt.CompoundTag persisted = data.getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG);
            if (persisted.getBoolean("advbreeding_guide")) return;
            net.minecraft.world.item.Item book = net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("patchouli", "guide_book"));
            if (book == null || book == net.minecraft.world.item.Items.AIR) return;
            net.minecraft.world.item.ItemStack stack = new net.minecraft.world.item.ItemStack(book);
            stack.getOrCreateTag().putString("patchouli:book", "advbreeding:guide");
            if (!sp.getInventory().add(stack)) sp.drop(stack, false);
            persisted.putBoolean("advbreeding_guide", true);
            data.put(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG, persisted);
        });
        ForgeHooks.init();
        AttSync.init();
        new IcBreed().onInitialize();
        Net.init();
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> IcBreedForgeClient.init(FMLJavaModLoadingContext.get().getModEventBus()));
    }
}
