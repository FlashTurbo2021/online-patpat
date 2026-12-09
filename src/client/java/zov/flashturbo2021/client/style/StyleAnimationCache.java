package zov.flashturbo2021.client.style;

import net.lopymine.patpat.client.config.resourcepack.CustomAnimationSettingsConfig;
import net.lopymine.patpat.client.config.resourcepack.FrameConfig;
import net.lopymine.patpat.client.config.resourcepack.SoundConfig;
import net.minecraft.resources.Identifier;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** PNG dimensions are loaded once per style and resource reload, never per frame. */
public final class StyleAnimationCache {
    private static final Map<PatStyle, CustomAnimationSettingsConfig> CACHE = new HashMap<>();
    private StyleAnimationCache() {}

    public static synchronized CustomAnimationSettingsConfig get(PatStyle style) {
        return CACHE.computeIfAbsent(style, value -> new CustomAnimationSettingsConfig(
                value.texture() != null ? value.texture()
                        : Identifier.fromNamespaceAndPath("patpat", "textures/default/patpat.png"),
                value.duration(), new FrameConfig(value.frames(), value.scaleX(), value.scaleY(),
                        value.offsetX(), value.offsetY(), value.offsetZ()),
                value.soundId() == null ? Optional.empty() : Optional.of(new SoundConfig(value.soundId().toString()))));
    }

    public static synchronized void clear() {
        CACHE.clear();
    }
}
