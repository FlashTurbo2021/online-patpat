package zov.flashturbo2021.client.mixin;

import me.enderkill98.proxlib.ProxPackets;
import me.enderkill98.proxlib.ProxPacketIdentifier;
import net.lopymine.patpat.client.packet.PatPatClientProxLibManager;
import net.lopymine.patpat.client.packet.PatPatClientProxLibPacketManager;
import net.lopymine.patpat.client.packet.PatPatClientProxLibPacketRateLimitManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zov.flashturbo2021.client.ConfigManager;
import zov.flashturbo2021.client.network.ProximityPatCodec;
import zov.flashturbo2021.client.network.ProximityPacketBudget;

@Mixin(value = PatPatClientProxLibPacketManager.class, remap = false)
public class PatPatClientProxLibPacketManagerMixin {
    @Unique private static final ProximityPacketBudget onlinePatpat$budget = new ProximityPacketBudget();

    @Inject(method = "onPat", at = @At("HEAD"), cancellable = true)
    private static void limitVanillaPackets(int entityId, CallbackInfo ci) {
        if (!PatPatClientProxLibManager.isEnabled()
                || PatPatClientProxLibPacketRateLimitManager.isLimitExceeded()) { ci.cancel(); return; }
        byte[] payload = ProximityPatCodec.encode(entityId, ConfigManager.getPatStyle());
        int cost = ProxPackets.fullyEncodeProxPacketToProxDataUnits(
                ProxPacketIdentifier.of(2, 0), payload).size();
        // Own the send on all supported PatPat releases, including 1.3.1/26.1,
        // whose upstream onPat body is empty.
        ci.cancel();
        if (onlinePatpat$budget.tryAcquire(cost, System.nanoTime())) {
            me.enderkill98.proxlib.client.ProxLib.sendPacket(net.minecraft.client.Minecraft.getInstance(),
                    ProxPacketIdentifier.of(2, 0), payload);
            PatPatClientProxLibPacketRateLimitManager.countPacket();
        }
    }

    @Inject(method = "register", at = @At("HEAD"), cancellable = true)
    private static void restoreProximityRegistration(CallbackInfo ci) {
        String minecraft = net.fabricmc.loader.api.FabricLoader.getInstance()
                .getModContainer("minecraft").orElseThrow().getMetadata().getVersion().getFriendlyString();
        if (minecraft.startsWith("26.1")) {
            zov.flashturbo2021.client.network.ProximityCompatibility.register();
            ci.cancel();
        }
    }

    @Inject(method = "encodeProxyPatPacket", at = @At("RETURN"), cancellable = true)
    private static void encodeStyle(int entityId, CallbackInfoReturnable<byte[]> cir) {
        cir.setReturnValue(ProximityPatCodec.appendStyle(cir.getReturnValue(), ConfigManager.getPatStyle()));
    }

    @Inject(method = "decodeProxyPatPacket", at = @At("RETURN"))
    private static void decodeStyle(byte[] data, CallbackInfoReturnable<Integer> cir) {
        // Always set default too, so switching back from a custom style clears the cache.
        zov.flashturbo2021.client.network.PendingProximityStyle.set(ProximityPatCodec.decodeStyle(data));
    }
}
