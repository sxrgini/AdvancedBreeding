package com.iiampanda.icbreed.block;

import com.iiampanda.icbreed.IcBreed;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
    private static final Identifier HAY_CARPET_ID = Identifier.fromNamespaceAndPath(IcBreed.MOD_ID, "hay_carpet");

    public static final Block HAY_CARPET = Registry.register(BuiltInRegistries.BLOCK, HAY_CARPET_ID,
            new CarpetBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, HAY_CARPET_ID))
                    .strength(0.1F)
                    .sound(BlockSoundSets.GRASS)
                    .ignitedByLava()));

    public static final Item HAY_CARPET_ITEM = Registry.register(BuiltInRegistries.ITEM, HAY_CARPET_ID,
            new BlockItem(HAY_CARPET, new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, HAY_CARPET_ID))
                    .useBlockDescriptionPrefix()));

    private static final Identifier FOOD_TROUGH_ID = Identifier.fromNamespaceAndPath(IcBreed.MOD_ID, "food_trough");

    public static final Block FOOD_TROUGH = Registry.register(BuiltInRegistries.BLOCK, FOOD_TROUGH_ID,
            new FoodTroughBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, FOOD_TROUGH_ID))
                    .strength(1.5F)
                    .sound(BlockSoundSets.WOOD)
                    .noOcclusion()
                    .ignitedByLava()));

    public static final Item FOOD_TROUGH_ITEM = Registry.register(BuiltInRegistries.ITEM, FOOD_TROUGH_ID,
            new BlockItem(FOOD_TROUGH, new Item.Properties()
                    .setId(ResourceKey.create(Registries.ITEM, FOOD_TROUGH_ID))
                    .useBlockDescriptionPrefix()));

    public static final net.minecraft.world.level.block.entity.BlockEntityType<FoodTroughBlockEntity> FOOD_TROUGH_BE = Registry.register(
            BuiltInRegistries.BLOCK_ENTITY_TYPE, FOOD_TROUGH_ID,
            new net.minecraft.world.level.block.entity.BlockEntityType<>(FoodTroughBlockEntity::new, java.util.Set.of(FOOD_TROUGH)));

    public static final net.minecraft.world.inventory.MenuType<TroughMenu> TROUGH_MENU = Registry.register(BuiltInRegistries.MENU, FOOD_TROUGH_ID,
            com.iiampanda.icbreed.mixin.MenuTypeInvoker.icbreed$create(TroughMenu::new, net.minecraft.world.flag.FeatureFlags.VANILLA_SET));
    private static final Identifier HONEY_CAULDRON_ID = Identifier.fromNamespaceAndPath(IcBreed.MOD_ID, "honey_cauldron");

    public static final Block HONEY_CAULDRON = Registry.register(BuiltInRegistries.BLOCK, HONEY_CAULDRON_ID,
            new HoneyCauldronBlock(BlockBehaviour.Properties.of()
                    .setId(ResourceKey.create(Registries.BLOCK, HONEY_CAULDRON_ID))
                    .strength(2.0F)
                    .requiresCorrectToolForDrops()
                    .noOcclusion()));

    private ModBlocks() {
    }

    public static void init() {
    }
}
