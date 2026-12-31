package dev.clockwork;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;

public class HookItem extends Item implements Charged {
    public HookItem(Properties properties) { super(properties); }

    @Override
    public int capacity() { return 1500; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        HitResult hit = player.pick(32, 0, false);
        if (hit.getType() != HitResult.Type.BLOCK || Charged.get(stack) < 25)
            return InteractionResultHolder.fail(stack);
        if (!level.isClientSide) {
            var line = hit.getLocation().subtract(player.getEyePosition());
            player.setDeltaMovement(line.normalize().scale(Math.min(2.2, 0.6 + line.length() * 0.06)).add(0, 0.3, 0));
            player.hurtMarked = true;
            player.resetFallDistance();
            player.getCooldowns().addCooldown(this, 20);
            Charged.set(stack, Charged.get(stack) - 25);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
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
