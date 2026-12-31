package dev.clockwork;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;

/** Записывает ходьбу и действия игрока, затем повторяет их с помощью латунного двойника. */
public class EchoBlockEntity extends KineticBlockEntity {
    static final String GHOST_TAG = "clockwork_echo";
    private static final int LIMIT = 1200;
    private static final int RADIUS = 32;

    private ListTag frames = new ListTag();
    private ListTag actions = new ListTag();
    private int length;
    private UUID recorder;
    private UUID ghost;
    private double time;
    private int nextAction;
    private boolean staleGhost;

    public EchoBlockEntity(BlockPos pos, BlockState state) {
        super(Clockwork.ECHO_BE.get(), pos, state);
    }

    private static void say(Player player, String key) {
        player.displayClientMessage(Component.translatable("block.clockwork.echo_machine." + key), true);
    }

    void toggleRecording(Player player) {
        if (recorder != null) {
            if (recorder.equals(player.getUUID())) stopRecording(player);
            else say(player, "busy");
            return;
        }
        if (!player.getItemBySlot(EquipmentSlot.HEAD).is(Clockwork.CHRONO_HELMET.get())) {
            say(player, "helmet");
            return;
        }
        removeGhost();
        EchoRecorder.stop(player.getUUID());
        recorder = player.getUUID();
        frames = new ListTag();
        actions = new ListTag();
        length = 0;
        EchoRecorder.start(recorder, this);
        say(player, "started");
    }

    private void stopRecording(Player player) {
        EchoRecorder.stop(recorder);
        recorder = null;
        time = 0;
        nextAction = 0;
        setChanged();
        if (player != null) say(player, "stopped");
    }

    void useTape(ItemStack tape, Player player) {
        if (recorder != null) {
            say(player, "busy");
        } else if (tape.has(DataComponents.CUSTOM_DATA)) {
            CompoundTag data = tape.get(DataComponents.CUSTOM_DATA).copyTag();
            removeGhost();
            load(data);
            time = 0;
            nextAction = 0;
            setChanged();
            say(player, "loaded");
        } else if (length > 0) {
            CompoundTag data = new CompoundTag();
            save(data);
            ItemStack written = new ItemStack(Clockwork.TAPE.get());
            written.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
            tape.shrink(1);
            player.getInventory().placeItemBackInInventory(written);
            say(player, "copied");
        } else {
            say(player, "empty");
        }
    }

    void record(String type, BlockPos pos, BlockState state) {
        BlockPos offset = pos.subtract(worldPosition);
        if (pos.equals(worldPosition) || offset.distManhattan(BlockPos.ZERO) > RADIUS * 2 || actions.size() >= 512)
            return;
        CompoundTag action = new CompoundTag();
        action.putInt("t", length);
        action.putString("type", type);
        action.putLong("pos", offset.asLong());
        action.put("state", NbtUtils.writeBlockState(state));
        actions.add(action);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel world)) return;
        if (staleGhost && ghost != null) {
            removeGhost();
            if (ghost == null) staleGhost = false;
        }
        if (recorder != null) {
            tickRecording(world);
        } else if (length > 0 && getSpeed() != 0 && !isOverStressed()) {
            tickPlayback(world);
        }
    }

    private void tickRecording(ServerLevel world) {
        Player player = world.getPlayerByUUID(recorder);
        if (player == null || !player.getItemBySlot(EquipmentSlot.HEAD).is(Clockwork.CHRONO_HELMET.get())
                || !player.blockPosition().closerThan(worldPosition, RADIUS) || length >= LIMIT) {
            stopRecording(player);
            return;
        }
        if (length % 2 == 0) {
            CompoundTag frame = new CompoundTag();
            frame.putDouble("x", player.getX() - worldPosition.getX());
            frame.putDouble("y", player.getY() - worldPosition.getY());
            frame.putDouble("z", player.getZ() - worldPosition.getZ());
            frame.putFloat("r", player.getYRot());
            frames.add(frame);
        }
        length++;
    }

    private void tickPlayback(ServerLevel world) {
        time += Math.max(0.25, Math.min(3.0, Math.abs(getSpeed()) / 64.0));
        while (nextAction < actions.size() && actions.getCompound(nextAction).getInt("t") <= time)
            perform(world, actions.getCompound(nextAction++));
        if (!frames.isEmpty()) {
            CompoundTag frame = frames.getCompound(Math.min(frames.size() - 1, (int) (time / 2)));
            ArmorStand stand = ghostStand(world);
            stand.moveTo(worldPosition.getX() + frame.getDouble("x"), worldPosition.getY() + frame.getDouble("y"),
                    worldPosition.getZ() + frame.getDouble("z"), frame.getFloat("r"), 0);
            stand.setYHeadRot(frame.getFloat("r"));
        }
        if (time >= length) {
            time = 0;
            nextAction = 0;
        }
    }

    private ArmorStand ghostStand(ServerLevel world) {
        if (ghost != null && world.getEntity(ghost) instanceof ArmorStand existing) return existing;
        ArmorStand stand = new ArmorStand(world, worldPosition.getX(), worldPosition.getY() + 1, worldPosition.getZ());
        stand.addTag(GHOST_TAG);
        stand.setNoGravity(true);
        stand.setInvulnerable(true);
        stand.setGlowingTag(true);
        stand.setNoBasePlate(true);
        stand.setShowArms(true);
        stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Clockwork.CHRONO_HELMET.get()));
        stand.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Clockwork.BRASS_CHESTPLATE.get()));
        stand.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Clockwork.BRASS_LEGGINGS.get()));
        stand.setItemSlot(EquipmentSlot.FEET, new ItemStack(Clockwork.BRASS_BOOTS.get()));
        world.addFreshEntity(stand);
        ghost = stand.getUUID();
        setChanged();
        return stand;
    }

    private void removeGhost() {
        if (ghost != null && level instanceof ServerLevel world && world.getEntity(ghost) != null) {
            world.getEntity(ghost).discard();
            ghost = null;
        }
    }

    void shutdown() {
        if (recorder != null) stopRecording(null);
        removeGhost();
    }

    private void perform(ServerLevel world, CompoundTag action) {
        BlockPos pos = worldPosition.offset(BlockPos.of(action.getLong("pos")));
        if (!world.isLoaded(pos)) return;
        BlockState wanted = NbtUtils.readBlockState(world.holderLookup(Registries.BLOCK), action.getCompound("state"));
        BlockState current = world.getBlockState(pos);
        boolean done = switch (action.getString("type")) {
            case "break" -> breakBlock(world, pos, wanted, current);
            case "place" -> placeBlock(world, pos, wanted, current);
            default -> press(world, pos, current);
        };
        world.sendParticles(done ? ParticleTypes.END_ROD : ParticleTypes.SMOKE,
                pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 4, 0.2, 0.2, 0.2, 0.01);
    }

    private boolean breakBlock(ServerLevel world, BlockPos pos, BlockState wanted, BlockState current) {
        ItemStack tool = new ItemStack(Items.IRON_PICKAXE);
        if (current.isAir() || !current.is(wanted.getBlock()) || current.hasBlockEntity()
                || current.getDestroySpeed(world, pos) < 0
                || (current.requiresCorrectToolForDrops() && !tool.isCorrectToolForDrops(current))) return false;
        if (current.getBlock() instanceof CropBlock crop && !crop.isMaxAge(current)) return false;
        var drops = Block.getDrops(current, world, pos, null, null, tool);
        world.destroyBlock(pos, false);
        for (ItemStack drop : drops) store(world, drop);
        return true;
    }

    private void store(ServerLevel world, ItemStack drop) {
        for (Direction side : Direction.values()) {
            Container container = HopperBlockEntity.getContainerAt(world, worldPosition.relative(side));
            if (container != null)
                drop = HopperBlockEntity.addItem(null, container, drop, side.getOpposite());
            if (drop.isEmpty()) return;
        }
        Block.popResource(world, worldPosition.above(), drop);
    }

    private boolean placeBlock(ServerLevel world, BlockPos pos, BlockState wanted, BlockState current) {
        var item = wanted.getBlock().asItem();
        if (item == Items.AIR || !current.canBeReplaced()) return false;
        BlockState placed = wanted.getBlock().defaultBlockState();
        placed = copy(wanted, placed, BlockStateProperties.FACING);
        placed = copy(wanted, placed, BlockStateProperties.HORIZONTAL_FACING);
        placed = copy(wanted, placed, BlockStateProperties.AXIS);
        if (wanted.hasProperty(BlockStateProperties.DOUBLE_BLOCK_HALF) || wanted.hasProperty(BlockStateProperties.BED_PART)
                || !placed.canSurvive(world, pos)) return false;
        for (Direction side : Direction.values()) {
            Container container = HopperBlockEntity.getContainerAt(world, worldPosition.relative(side));
            if (container == null) continue;
            for (int slot = 0; slot < container.getContainerSize(); slot++) {
                if (!container.getItem(slot).is(item)) continue;
                container.removeItem(slot, 1);
                container.setChanged();
                world.setBlock(pos, placed, Block.UPDATE_ALL);
                return true;
            }
        }
        return false;
    }

    private static <T extends Comparable<T>> BlockState copy(BlockState from, BlockState to, Property<T> property) {
        return from.hasProperty(property) && to.hasProperty(property)
                ? to.setValue(property, from.getValue(property)) : to;
    }

    private boolean press(ServerLevel world, BlockPos pos, BlockState current) {
        if (current.getBlock() instanceof LeverBlock lever) {
            lever.pull(current, world, pos, null);
            return true;
        }
        if (current.getBlock() instanceof ButtonBlock button && !current.getValue(ButtonBlock.POWERED)) {
            button.press(current, world, pos, null);
            return true;
        }
        return false;
    }

    private void save(CompoundTag tag) {
        tag.put("Frames", frames.copy());
        tag.put("Actions", actions.copy());
        tag.putInt("Length", length);
    }

    private void load(CompoundTag tag) {
        frames = tag.getList("Frames", Tag.TAG_COMPOUND).copy();
        actions = tag.getList("Actions", Tag.TAG_COMPOUND).copy();
        length = tag.getInt("Length");
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (clientPacket) return;
        save(tag);
        if (ghost != null) tag.putUUID("Ghost", ghost);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (clientPacket) return;
        load(tag);
        if (tag.hasUUID("Ghost")) {
            ghost = tag.getUUID("Ghost");
            staleGhost = true;
        }
    }
}
