package zov.flashturbo2021.client.mixin;

import net.lopymine.patpat.client.resourcepack.PatPatClientResourcePackManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import zov.flashturbo2021.client.style.StyleAnimationCache;

@Mixin(value = PatPatClientResourcePackManager.class, remap = false)
public class PatPatResourceReloadMixin {
    @Inject(method = "reload", at = @At("HEAD"))
    private void clearStyleCache(CallbackInfo ci) {
        StyleAnimationCache.clear();
    }
}
