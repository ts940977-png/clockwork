package dev.clockwork;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;

/** Копает площадь 3x3 по стороне блока, на которую смотрит игрок. */
final class AreaMining {
    private static boolean busy;

    static void mine(ItemStack stack, BlockPos center, LivingEntity miner) {
        if (busy || !(miner instanceof ServerPlayer player) || player.isShiftKeyDown()) return;
        if (!(player.pick(8, 0, false) instanceof BlockHitResult hit)) return;
        Direction.Axis axis = hit.getDirection().getAxis();
        busy = true;
        try {
            for (int a = -1; a <= 1; a++) {
                for (int b = -1; b <= 1; b++) {
                    if ((a == 0 && b == 0) || Charged.get(stack) == 0) continue;
                    BlockPos pos = switch (axis) {
                        case X -> center.offset(0, a, b);
                        case Y -> center.offset(a, 0, b);
                        case Z -> center.offset(a, b, 0);
                    };
                    var level = player.level();
                    var state = level.getBlockState(pos);
                    if (state.isAir() || state.hasBlockEntity() || state.getDestroySpeed(level, pos) < 0
                            || !stack.isCorrectToolForDrops(state)) continue;
                    player.gameMode.destroyBlock(pos);
                }
            }
        } finally {
            busy = false;
        }
    }
}
