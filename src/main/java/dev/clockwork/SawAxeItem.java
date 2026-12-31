package dev.clockwork;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class SawAxeItem extends AxeItem implements Charged {
    public SawAxeItem(Properties properties) {
        super(Tiers.DIAMOND, properties.attributes(AxeItem.createAttributes(Tiers.DIAMOND, 5f, -3f)));
    }

    @Override
    public int capacity() { return 1500; }

    @Override
    public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (level.isClientSide || !state.is(BlockTags.LOGS) || miner.isShiftKeyDown()) return true;
        var queue = new ArrayDeque<BlockPos>();
        var seen = new HashSet<BlockPos>();
        queue.add(pos);
        seen.add(pos);
        int cut = 0;
        while (!queue.isEmpty() && cut < 64 && Charged.get(stack) > 0) {
            BlockPos current = queue.poll();
            for (Direction side : Direction.values()) {
                BlockPos next = current.relative(side);
                if (seen.add(next) && level.getBlockState(next).is(BlockTags.LOGS)) queue.add(next);
            }
            if (!current.equals(pos) && level.destroyBlock(current, true, miner)) {
                cut++;
                Charged.set(stack, Charged.get(stack) - 1);
            }
        }
        return true;
    }

    @Override
    public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) { }

    @Override
    public boolean shouldCauseBlockBreakReset(ItemStack oldStack, ItemStack newStack) {
        return !newStack.is(oldStack.getItem());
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
