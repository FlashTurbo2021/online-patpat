package zov.flashturbo2021.client.mixin;

import net.lopymine.patpat.client.config.resourcepack.PlayerConfig;
import net.lopymine.patpat.client.manager.PatPatClientManager;
import net.lopymine.patpat.entity.PatEntity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import zov.flashturbo2021.client.ConfigManager;
import zov.flashturbo2021.client.duck.StyleablePatEntity;

@Mixin(value = PatPatClientManager.class, remap = false)
public class PatPatClientManagerMixin {
	@Inject(method = "pat", at = @At("RETURN"))
	private static void onPat(LivingEntity entity, PlayerConfig whoPatted, CallbackInfoReturnable<PatEntity> cir) {
		PatEntity patEntity = cir.getReturnValue();
		if (patEntity != null && patEntity instanceof StyleablePatEntity styleable) {
			net.minecraft.client.player.LocalPlayer localPlayer = net.minecraft.client.Minecraft.getInstance().player;
            java.util.UUID author = whoPatted == null ? null : whoPatted.getUuid();
            boolean isLocal = localPlayer != null && zov.flashturbo2021.client.style.PatAuthor.isLocal(
                    author, localPlayer.getUUID(), PlayerConfig.currentSession().getUuid());

			if (isLocal) {
				styleable.setPatStyleId(ConfigManager.getPatStyle());
			} else {
				if (whoPatted != null && whoPatted.getUuid() != null) {
					String remoteStyle = zov.flashturbo2021.client.RemoteStyleManager.getRemoteStyle(whoPatted.getUuid());
                    styleable.setPatStyleId(remoteStyle == null ? "default" : remoteStyle);
				}
			}
		}
	}
}
