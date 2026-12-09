package zov.flashturbo2021.client.mixin;

import net.lopymine.patpat.client.resourcepack.PatPatClientSoundManager;
import net.lopymine.patpat.entity.PatEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mixin(value = PatPatClientSoundManager.class, remap = false)
public class PatPatClientSoundManagerMixin {
    private static final Map<UUID, Long> lastSoundTimes = new HashMap<>();

    @Inject(method = "playSound", at = @At("HEAD"), cancellable = true)
    private static void onPlaySound(PatEntity whoPatted, Player pattedEntity, double volume, CallbackInfo ci) {
        if (whoPatted == null || whoPatted.getEntity() == null) return;
        UUID uuid = whoPatted.getEntity().getUUID();
        long now = System.currentTimeMillis();
        long lastTime = lastSoundTimes.getOrDefault(uuid, 0L);
        int duration = whoPatted.getAnimation().getDuration();

        if (now - lastTime < duration) {
            ci.cancel();
        } else {
            lastSoundTimes.put(uuid, now);
        }
    }
}
