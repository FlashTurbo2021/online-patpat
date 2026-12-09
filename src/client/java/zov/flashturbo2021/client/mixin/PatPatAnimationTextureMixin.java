package zov.flashturbo2021.client.mixin;

import com.mojang.blaze3d.platform.NativeImage;
import net.lopymine.patpat.client.config.resourcepack.CustomAnimationSettingsConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = CustomAnimationSettingsConfig.class, remap = false)
public class PatPatAnimationTextureMixin {
    @Shadow @Final private Identifier texture;
    @Shadow private int textureWidth;
    @Shadow private int textureHeight;

    @Inject(method = "loadSize", at = @At("HEAD"), cancellable = true)
    private void loadAndCloseTexture(CallbackInfo ci) {
        ci.cancel();
        var resource = Minecraft.getInstance().getResourceManager().getResource(texture);
        if (resource.isEmpty()) return;
        // Upstream 1.2.4 leaves both the stream and native image open.
        try (var input = resource.get().open(); var image = NativeImage.read(input)) {
            textureWidth = image.getWidth();
            textureHeight = image.getHeight();
        } catch (java.io.IOException e) {
            org.slf4j.LoggerFactory.getLogger("OnlinePatPat").warn("Cannot read animation texture {}", texture, e);
        }
    }
}
