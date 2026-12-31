package dev.clockwork;

import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

@EventBusSubscriber(modid = Clockwork.ID, value = Dist.CLIENT)
public class JetpackClient {
    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        var player = mc.player;
        if (player == null || mc.isPaused() || player.getAbilities().flying || player.isPassenger()) return;
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!(chest.getItem() instanceof JetpackItem) || Charged.get(chest) == 0) return;

        var motion = player.getDeltaMovement();
        boolean up = player.input.jumping;
        boolean hover = !up && player.input.shiftKeyDown && !player.onGround() && motion.y < -0.1;
        if (!up && !hover) return;

        double y = up ? Math.min(motion.y + 0.12, 0.45) : -0.1;
        player.setDeltaMovement(motion.x, y, motion.z);
        player.level().addParticle(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.6, player.getZ(), 0, -0.2, 0);
        PacketDistributor.sendToServer(new ThrustPayload());
    }
}
