package dev.clockwork;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class MagnetItem extends Item implements Charged {
    public MagnetItem(Properties properties) { super(properties); }

    @Override
    public int capacity() { return 1200; }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || level.getGameTime() % 5 != 0 || !(entity instanceof Player player)) return;
        if (player.isShiftKeyDown() || player.isSpectator() || Charged.get(stack) == 0) return;
        var items = level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(6),
                drop -> drop.isAlive() && !drop.hasPickUpDelay());
        if (items.isEmpty()) return;
        items.forEach(drop -> drop.setPos(player.getX(), player.getY(), player.getZ()));
        Charged.set(stack, Charged.get(stack) - 1);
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
