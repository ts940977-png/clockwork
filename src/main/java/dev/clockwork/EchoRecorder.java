package dev.clockwork;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/** Передаёт действия игрока той эхо-машине, которая сейчас его записывает. */
final class EchoRecorder {
    private static final Map<UUID, EchoBlockEntity> ACTIVE = new HashMap<>();

    static void start(UUID player, EchoBlockEntity machine) { ACTIVE.put(player, machine); }

    static void stop(UUID player) { ACTIVE.remove(player); }

    private static void record(Entity entity, String type, BlockPos pos, BlockState state) {
        if (entity == null || entity.level().isClientSide) return;
        EchoBlockEntity machine = ACTIVE.get(entity.getUUID());
        if (machine != null && !machine.isRemoved() && machine.getLevel() == entity.level())
            machine.record(type, pos, state);
    }

    static void onBreak(BlockEvent.BreakEvent event) {
        record(event.getPlayer(), "break", event.getPos(), event.getState());
    }

    static void onPlace(BlockEvent.EntityPlaceEvent event) {
        record(event.getEntity(), "place", event.getPos(), event.getPlacedBlock());
    }

    static void onUse(PlayerInteractEvent.RightClickBlock event) {
        BlockState state = event.getLevel().getBlockState(event.getPos());
        if (state.getBlock() instanceof LeverBlock || state.getBlock() instanceof ButtonBlock)
            record(event.getEntity(), "use", event.getPos(), state);
    }

    /** Двойника нельзя раздеть. */
    static void onTouchGhost(PlayerInteractEvent.EntityInteractSpecific event) {
        if (event.getTarget().getTags().contains(EchoBlockEntity.GHOST_TAG)) event.setCanceled(true);
    }
}
