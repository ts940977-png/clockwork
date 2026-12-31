package dev.clockwork;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/** Предмет, который хранит заряд. */
public interface Charged {
    int capacity();

    static int get(ItemStack stack) {
        return stack.getOrDefault(Clockwork.CHARGE.get(), 0);
    }

    static void set(ItemStack stack, int value) {
        int max = stack.getItem() instanceof Charged item ? item.capacity() : 0;
        stack.set(Clockwork.CHARGE.get(), Math.max(0, Math.min(max, value)));
    }

    static int barWidth(ItemStack stack) {
        return Math.round(13f * get(stack) / ((Charged) stack.getItem()).capacity());
    }

    static void tooltip(ItemStack stack, List<Component> lines) {
        lines.add(Component.translatable("item.clockwork.charge", get(stack), ((Charged) stack.getItem()).capacity()));
        lines.add(Component.translatable(stack.getDescriptionId() + ".desc"));
    }
}
