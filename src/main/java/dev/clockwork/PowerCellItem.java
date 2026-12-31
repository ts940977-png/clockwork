package dev.clockwork;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class PowerCellItem extends Item implements Charged {
    public PowerCellItem(Properties properties) { super(properties); }

    @Override
    public int capacity() { return 10000; }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || level.getGameTime() % 10 != 0 || !(entity instanceof Player player)) return;
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize() && Charged.get(stack) > 0; i++) {
            ItemStack target = inventory.getItem(i);
            if (!(target.getItem() instanceof Charged other) || target.getItem() instanceof PowerCellItem) continue;
            int moved = Math.min(Math.min(50, Charged.get(stack)), other.capacity() - Charged.get(target));
            if (moved <= 0) continue;
            Charged.set(target, Charged.get(target) + moved);
            Charged.set(stack, Charged.get(stack) - moved);
        }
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
