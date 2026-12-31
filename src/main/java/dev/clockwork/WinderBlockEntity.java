package dev.clockwork;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class WinderBlockEntity extends KineticBlockEntity {
    ItemStack spring = ItemStack.EMPTY;

    public WinderBlockEntity(BlockPos pos, BlockState state) {
        super(Clockwork.WINDER_BE.get(), pos, state);
    }

    void setSpring(ItemStack stack) {
        spring = stack;
        setChanged();
        sendData();
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null || level.isClientSide || spring.isEmpty() || isOverStressed()) return;
        if (!(spring.getItem() instanceof SpringItem item)) return;
        int charge = Charged.get(spring);
        int speed = (int) Math.abs(getSpeed());
        if (speed == 0 || charge >= item.capacity() || level.getGameTime() % 10 != 0) return;
        Charged.set(spring, charge + Math.max(1, speed / 8));
        setChanged();
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.put("Spring", spring.saveOptional(registries));
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        spring = ItemStack.parseOptional(registries, tag.getCompound("Spring"));
    }
}
