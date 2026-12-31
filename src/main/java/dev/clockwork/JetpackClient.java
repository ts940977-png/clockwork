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
    /** Раскрутка турбины от 0 до 1: тяга нарастает и спадает не мгновенно. */
    private static float spool;

    @SubscribeEvent
    public static void tick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        var player = mc.player;
        if (player == null || mc.isPaused()) return;
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (player.getAbilities().flying || player.isPassenger() || player.isInWater()
                || !(chest.getItem() instanceof JetpackItem) || Charged.get(chest) == 0) {
            spool = 0;
            return;
        }

        var motion = player.getDeltaMovement();
        boolean up = player.input.jumping;
        boolean hover = !up && player.input.shiftKeyDown && !player.onGround() && motion.y < -0.1;
        spool = up ? Math.min(1f, spool + 0.1f) : Math.max(0f, spool - 0.15f);
        if (spool == 0 && !hover) return;

        double y = hover ? motion.y + (-0.1 - motion.y) * 0.25
                : Math.min(motion.y + 0.13 * spool, Math.max(motion.y, 0.5));
        double x = motion.x, z = motion.z;
        if (!player.onGround() && player.input.forwardImpulse > 0) {
            var look = player.getLookAngle().multiply(1, 0, 1).normalize();
            x += look.x * 0.025;
            z += look.z * 0.025;
        }
        player.setDeltaMovement(x, y, z);
        player.level().addParticle(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.6, player.getZ(), 0, -0.2, 0);
        PacketDistributor.sendToServer(new ThrustPayload());
    }
}
