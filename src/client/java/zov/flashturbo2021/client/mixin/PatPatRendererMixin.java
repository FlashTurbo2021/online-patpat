package zov.flashturbo2021.client.mixin;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import zov.flashturbo2021.client.ConfigManager;
import zov.flashturbo2021.client.NoPatPatClient;
import zov.flashturbo2021.client.relay.WebSocketRelayManager;

@Mixin(targets = "net.lopymine.patpat.client.render.PatPatClientRenderer", remap = false)
public class PatPatRendererMixin {

    @Inject(method = "registerClientPacket(Lnet/lopymine/patpat/client/render/PatPatClientRenderer$PatPacket;)V", at = @At("HEAD"))
    private static void onRegisterClientPacket(@org.spongepowered.asm.mixin.injection.Coerce Object packet, CallbackInfo ci) {
        if (ConfigManager.isEnabled() && ConfigManager.MODE_WEBSOCKET.equals(ConfigManager.getMode())) {
            if (WebSocketRelayManager.isConnected()) {
                try {
                    java.lang.reflect.Method method = packet.getClass().getMethod("pattedEntity");
                    LivingEntity entity = (LivingEntity) method.invoke(packet);
                    if (entity != null) {
                        NoPatPatClient.LOGGER.info("[NoPatPat] Sending pat to entity {} via WebSocket (Intercepted)", entity.getId());
                        WebSocketRelayManager.sendPat(entity.getId());
                    }
                } catch (Exception e) {
                    NoPatPatClient.LOGGER.error("[NoPatPat] Failed to extract entity from PatPacket", e);
                }
            }
        }
    }
}
