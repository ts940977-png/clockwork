package dev.clockwork;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

public class SpringItem extends Item {
    public static final int MAX = 1000;
    private static final int COST = 100;

    public SpringItem(Properties properties) { super(properties); }

    public static int charge(ItemStack stack) {
        return stack.getOrDefault(Clockwork.CHARGE.get(), 0);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (charge(stack) < COST) return InteractionResultHolder.fail(stack);
        if (!level.isClientSide) {
            stack.set(Clockwork.CHARGE.get(), charge(stack) - COST);
            player.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, 200, 1));
            player.getCooldowns().addCooldown(this, 200);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) { return true; }

    @Override
    public int getBarWidth(ItemStack stack) { return Math.round(13f * charge(stack) / MAX); }

    @Override
    public int getBarColor(ItemStack stack) { return 0xE0B040; }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.clockwork.spring.charge", charge(stack), MAX));
    }
}
