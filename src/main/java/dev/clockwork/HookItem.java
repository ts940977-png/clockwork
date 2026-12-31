package dev.clockwork;

import java.util.List;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
            var rope = (ServerLevel) level;
            for (int i = 2; i < 20; i++) {
                var point = player.getEyePosition().add(line.scale(i / 20.0));
                rope.sendParticles(ParticleTypes.CRIT, point.x, point.y - 0.2, point.z, 1, 0, 0, 0, 0);
            }
            level.playSound(null, player.blockPosition(), SoundEvents.FISHING_BOBBER_THROW,
                    SoundSource.PLAYERS, 1f, 0.7f);
            var pull = line.normalize().scale(Math.min(2.2, 0.6 + line.length() * 0.06)).add(0, 0.3, 0);
            player.setDeltaMovement(player.getDeltaMovement().scale(0.4).add(pull));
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
