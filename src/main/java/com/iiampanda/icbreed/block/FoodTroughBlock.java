package com.iiampanda.icbreed.block;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A low wooden trough with six food slots. Animals eat from it when they are hungry. */
public class FoodTroughBlock extends Block implements EntityBlock {
    private static final VoxelShape SHAPE = Block.box(1.0, 0.0, 1.0, 15.0, 6.0, 15.0);

    public static final net.minecraft.world.level.block.state.properties.BooleanProperty FILLED =
            net.minecraft.world.level.block.state.properties.BooleanProperty.create("filled");

    public FoodTroughBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FILLED, false));
    }

    @Override
    protected void createBlockStateDefinition(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FILLED);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FoodTroughBlockEntity(pos, state);
    }

    private static void openFor(Player player, FoodTroughBlockEntity be) {
        if (be.getLevel() instanceof net.minecraft.server.level.ServerLevel sl) {
            var region = com.iiampanda.icbreed.traits.Pasture.regionAt(sl, be.getBlockPos());
            Component msg = Component.translatable(com.iiampanda.icbreed.traits.Pasture.label(region.kind))
                    .append(region.enclosed() ? Component.literal(" - " + region.troughs.size() + " x ").append(Component.translatable("block.advbreeding.food_trough")) : Component.empty());
            player.displayClientMessage(msg, true);
        }
        player.openMenu(new SimpleMenuProvider((id, inv, p) -> new TroughMenu(id, inv, be),
                Component.translatable("block.advbreeding.food_trough")));
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof FoodTroughBlockEntity be) openFor(player, be);
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof FoodTroughBlockEntity be) Containers.dropContents(level, pos, be);
        super.playerWillDestroy(level, pos, state, player);
    }
}
