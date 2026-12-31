package dev.clockwork;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.CropBlock;
import net.neoforged.neoforge.common.Tags;

/** Небольшие устройства: одни работают из инвентаря, другие по правой кнопке. */
public class GadgetItem extends Item implements Charged {
    public enum Kind { UMBRELLA, BREATHER, EXTINGUISHER, FEEDER, ANKLET, SCANNER, BLOWER, LAUNCHER, WATERING_CAN }

    private final Kind kind;

    public GadgetItem(Properties properties, Kind kind) {
        super(properties);
        this.kind = kind;
    }

    @Override
    public int capacity() { return 1000; }

    private static void spend(ItemStack stack, int amount) {
        Charged.set(stack, Charged.get(stack) - amount);
    }

    private static void effect(Player player, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> type,
            int ticks, int power) {
        player.addEffect(new MobEffectInstance(type, ticks, power, false, false));
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide || !(entity instanceof Player player) || player.isSpectator()) return;
        if (Charged.get(stack) == 0) return;
        boolean second = level.getGameTime() % 20 == 0;
        switch (kind) {
            case UMBRELLA -> {
                if ((selected || player.getOffhandItem() == stack) && !player.onGround()
                        && !player.getAbilities().flying) {
                    effect(player, MobEffects.SLOW_FALLING, 10, 0);
                    if (second) spend(stack, 1);
                }
            }
            case BREATHER -> {
                if (player.isUnderWater()) {
                    effect(player, MobEffects.WATER_BREATHING, 40, 0);
                    if (second) spend(stack, 2);
                }
            }
            case EXTINGUISHER -> {
                if (player.isOnFire()) {
                    player.clearFire();
                    spend(stack, 20);
                }
            }
            case ANKLET -> {
                if (player.isSprinting()) {
                    effect(player, MobEffects.MOVEMENT_SPEED, 10, 1);
                    if (second) spend(stack, 1);
                }
            }
            case FEEDER -> {
                if (level.getGameTime() % 40 == 0 && player.getFoodData().getFoodLevel() <= 16) feed(stack, level, player);
            }
            default -> { }
        }
    }

    private static void feed(ItemStack stack, Level level, Player player) {
        var inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack food = inventory.getItem(i);
            var values = food.get(DataComponents.FOOD);
            if (values == null || !values.effects().isEmpty()) continue;
            boolean single = food.getCount() == 1;
            ItemStack rest = player.eat(level, food);
            if (rest != food) {
                if (single) inventory.setItem(i, rest);
                else inventory.placeItemBackInInventory(rest);
            }
            spend(stack, 10);
            return;
        }
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        int cost = switch (kind) {
            case SCANNER -> 50;
            case BLOWER -> 20;
            case LAUNCHER -> 100;
            default -> 0;
        };
        if (cost == 0) return InteractionResultHolder.pass(stack);
        if (Charged.get(stack) < cost) return InteractionResultHolder.fail(stack);
        if (!level.isClientSide) {
            switch (kind) {
                case SCANNER -> scan(level, player);
                case BLOWER -> blow(level, player);
                case LAUNCHER -> {
                    var motion = player.getDeltaMovement();
                    player.setDeltaMovement(motion.x, 1.3, motion.z);
                    player.hurtMarked = true;
                    player.resetFallDistance();
                    effect(player, MobEffects.SLOW_FALLING, 100, 0);
                }
                default -> { }
            }
            spend(stack, cost);
            player.getCooldowns().addCooldown(this, 30);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    private static void scan(Level level, Player player) {
        BlockPos from = player.blockPosition();
        var found = BlockPos.findClosestMatch(from, 12, 12,
                pos -> level.getBlockState(pos).is(Tags.Blocks.ORES));
        Component message = found.map(pos -> (Component) Component.translatable("item.clockwork.scanner.found",
                        level.getBlockState(pos).getBlock().getName(), pos.getX(), pos.getY(), pos.getZ()))
                .orElseGet(() -> Component.translatable("item.clockwork.scanner.none"));
        player.displayClientMessage(message, false);
    }

    private static void blow(Level level, Player player) {
        var look = player.getLookAngle();
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(6), other -> other != player && !(other instanceof ServerPlayer))) {
            var toTarget = target.position().subtract(player.position()).normalize();
            if (toTarget.dot(look) < 0.5) continue;
            target.push(look.x * 1.4, 0.35, look.z * 1.4);
            target.hurtMarked = true;
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if (kind != Kind.WATERING_CAN) return InteractionResult.PASS;
        Level level = context.getLevel();
        ItemStack stack = context.getItemInHand();
        if (level.isClientSide) return InteractionResult.SUCCESS;
        BlockPos center = context.getClickedPos();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-1, 0, -1), center.offset(1, 1, 1))) {
            var state = level.getBlockState(pos);
            if (Charged.get(stack) < 5) break;
            if (!(state.getBlock() instanceof CropBlock crop) || crop.isMaxAge(state)) continue;
            level.setBlock(pos, crop.getStateForAge(crop.getAge(state) + 1), 3);
            spend(stack, 5);
        }
        if (context.getPlayer() != null) context.getPlayer().getCooldowns().addCooldown(this, 20);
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
