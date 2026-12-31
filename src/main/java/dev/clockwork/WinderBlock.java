package dev.clockwork;

import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class WinderBlock extends HorizontalKineticBlock implements IBE<WinderBlockEntity> {
    public WinderBlock(Properties properties) { super(properties); }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(HORIZONTAL_FACING).getAxis();
    }

    @Override
    public boolean hasShaftTowards(LevelReader level, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == getRotationAxis(state);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(held.getItem() instanceof SpringItem))
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!(level.getBlockEntity(pos) instanceof WinderBlockEntity winder) || !winder.spring.isEmpty())
            return ItemInteractionResult.FAIL;
        if (!level.isClientSide) winder.setSpring(held.split(1));
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
            Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof WinderBlockEntity winder) || winder.spring.isEmpty())
            return InteractionResult.PASS;
        if (!level.isClientSide) {
            player.getInventory().placeItemBackInInventory(winder.spring);
            winder.setSpring(ItemStack.EMPTY);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof WinderBlockEntity winder)
            popResource(level, pos, winder.spring);
        super.onRemove(state, level, pos, newState, moved);
    }

    @Override
    public Class<WinderBlockEntity> getBlockEntityClass() { return WinderBlockEntity.class; }

    @Override
    public BlockEntityType<? extends WinderBlockEntity> getBlockEntityType() { return Clockwork.WINDER_BE.get(); }
}
