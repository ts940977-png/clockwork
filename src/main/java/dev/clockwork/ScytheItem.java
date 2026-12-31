package dev.clockwork;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;

public class ScytheItem extends Item implements Charged {
    public ScytheItem(Properties properties) { super(properties); }

    @Override
    public int capacity() { return 1000; }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        if (!(context.getLevel() instanceof ServerLevel level)) return InteractionResult.SUCCESS;
        BlockPos center = context.getClickedPos();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-2, 0, -2), center.offset(2, 1, 2))) {
            var state = level.getBlockState(pos);
            if (Charged.get(stack) == 0) break;
            if (!(state.getBlock() instanceof CropBlock crop) || !crop.isMaxAge(state)) continue;
            boolean replanted = false;
            for (ItemStack drop : Block.getDrops(state, level, pos, null)) {
                if (!replanted && drop.is(crop.asItem())) {
                    drop.shrink(1);
                    replanted = true;
                }
                if (!drop.isEmpty()) Block.popResource(level, pos, drop);
            }
            level.setBlock(pos, crop.getStateForAge(0), 3);
            Charged.set(stack, Charged.get(stack) - 1);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) { return true; }

    @Override
    public int getBarWidth(ItemStack stack) { return Charged.barWidth(stack); }

    @Override
    public int getBarColor(ItemStack stack) { return 0xE0B040; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        Charged.tooltip(stack, lines);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || !newStack.is(oldStack.getItem());
    }
}
