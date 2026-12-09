package zov.flashturbo2021.client.mixin;

import zov.flashturbo2021.client.duck.StyleablePatEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import net.lopymine.patpat.client.config.resourcepack.CustomAnimationSettingsConfig;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zov.flashturbo2021.client.style.PatStyle;
import zov.flashturbo2021.client.style.PatStyleRegistry;


@Mixin(targets = "net.lopymine.patpat.entity.PatEntity", remap = false)
public class PatEntityStyleMixin implements StyleablePatEntity {

	@Unique
	private String styleId = "default";

	@Override
	public String getPatStyleId() {
		return styleId;
	}

	@Override
	public void setPatStyleId(String style) {
		this.styleId = style;
	}


	@Inject(method = "getAnimation", at = @At("RETURN"), cancellable = true)
	public void onGetAnimation(CallbackInfoReturnable<CustomAnimationSettingsConfig> cir) {
		if (styleId != null && !"default".equals(styleId)) {
			PatStyle style = PatStyleRegistry.getStyle(styleId);
			if (style != null) {
                cir.setReturnValue(zov.flashturbo2021.client.style.StyleAnimationCache.get(style));
			}
		}
	}
}
