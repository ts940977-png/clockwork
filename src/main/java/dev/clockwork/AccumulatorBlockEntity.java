package dev.clockwork;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;

public class AccumulatorBlockEntity extends KineticBlockEntity {
    public static final int MAX = 20000;
    int energy;

    public AccumulatorBlockEntity(BlockPos pos, BlockState state) {
        super(Clockwork.ACCUMULATOR_BE.get(), pos, state);
    }

    void report(Player player) {
        player.displayClientMessage(Component.translatable("block.clockwork.accumulator.energy", energy, MAX), true);
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || isOverStressed() || energy >= MAX) return;
        int speed = (int) Math.abs(getSpeed());
        if (speed == 0) return;
        energy = Math.min(MAX, energy + Math.max(1, speed / 8));
        setChanged();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy = tag.getInt("Energy");
    }
}
