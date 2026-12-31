package dev.clockwork;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Клиент сообщает серверу, что джетпак работает в этот тик. */
public record ThrustPayload() implements CustomPacketPayload {
    public static final Type<ThrustPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Clockwork.ID, "thrust"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ThrustPayload> CODEC =
            StreamCodec.unit(new ThrustPayload());

    @Override
    public Type<ThrustPayload> type() { return TYPE; }

    static void handle(ThrustPayload payload, IPayloadContext context) {
        var player = context.player();
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof JetpackItem) || Charged.get(chest) == 0) return;
        Charged.set(chest, Charged.get(chest) - 1);
        player.resetFallDistance();
    }
}
