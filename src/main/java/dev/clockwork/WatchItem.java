package dev.clockwork;

import java.util.List;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class WatchItem extends Item implements Charged {
    public WatchItem(Properties properties) { super(properties); }

    @Override
    public int capacity() { return 1000; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.success(stack);
        if (player.isShiftKeyDown()) {
            stack.set(Clockwork.HOME.get(), GlobalPos.of(level.dimension(), player.blockPosition()));
            player.displayClientMessage(Component.translatable("item.clockwork.recall_watch.saved"), true);
            return InteractionResultHolder.consume(stack);
        }
        GlobalPos home = stack.get(Clockwork.HOME.get());
        if (home == null || !home.dimension().equals(level.dimension()) || Charged.get(stack) < 200)
            return InteractionResultHolder.fail(stack);
        var pos = home.pos();
        player.teleportTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5);
        player.resetFallDistance();
        player.getCooldowns().addCooldown(this, 100);
        Charged.set(stack, Charged.get(stack) - 200);
        return InteractionResultHolder.consume(stack);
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
