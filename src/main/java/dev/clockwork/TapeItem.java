package dev.clockwork;

import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

public class TapeItem extends Item {
    public TapeItem(Properties properties) { super(properties); }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.translatable(stack.has(DataComponents.CUSTOM_DATA)
                ? "item.clockwork.punch_tape.full" : "item.clockwork.punch_tape.empty"));
    }
}
