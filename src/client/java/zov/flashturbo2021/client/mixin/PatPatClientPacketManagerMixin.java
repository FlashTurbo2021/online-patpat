package zov.flashturbo2021.client.mixin;

import net.lopymine.patpat.client.packet.PatPatClientPacketManager;
import net.lopymine.patpat.packet.s2c.PatEntityS2CPacketV2;
import net.lopymine.patpat.packet.S2CPatPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = PatPatClientPacketManager.class, remap = false)
public class PatPatClientPacketManagerMixin {

    @Inject(method = "handlePatting", at = @At("HEAD"))
    private static void onHandlePatting(S2CPatPacket<?> incoming, boolean isReplay, CallbackInfo ci) {
        String style = zov.flashturbo2021.client.network.PendingProximityStyle.take();
        if (style != null && incoming instanceof PatEntityS2CPacketV2 packet) {
            net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
            if (mc.level != null) {
                net.minecraft.world.entity.Entity whoPattedEntity = mc.level.getEntity(packet.getWhoPattedId());
                if (whoPattedEntity != null) {
                    zov.flashturbo2021.client.RemoteStyleManager.putRemoteStyle(
                            whoPattedEntity.getUUID(),
                            style
                    );
                }
            }
        }
    }
}
