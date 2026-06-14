package zov.flashturbo2021.client;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.UUID;
import java.util.function.BiConsumer;

public class PatPatIntegration {
	private static boolean available = false;
	private static Method registerServerPacketMethod;
	private static Constructor<?> patPacketConstructor;
	private static Method playerConfigOfMethod;
	private static Method patPacketPattedEntityMethod;
	private static Method patPacketPlayerConfigMethod;
	private static Method playerConfigGetUuidMethod;

	static {
		try {
			Class<?> rendererClass = Class.forName("net.lopymine.patpat.client.render.PatPatClientRenderer");
			Class<?> patPacketClass = Class.forName("net.lopymine.patpat.client.render.PatPatClientRenderer$PatPacket");
			Class<?> playerConfigClass = Class.forName("net.lopymine.patpat.client.config.resourcepack.PlayerConfig");

			registerServerPacketMethod = rendererClass.getMethod("registerServerPacket", patPacketClass);
			patPacketConstructor = patPacketClass.getConstructor(LivingEntity.class, playerConfigClass, net.minecraft.client.player.LocalPlayer.class, boolean.class);
			playerConfigOfMethod = playerConfigClass.getMethod("of", String.class, UUID.class);
			patPacketPattedEntityMethod = patPacketClass.getMethod("pattedEntity");
			patPacketPlayerConfigMethod = patPacketClass.getMethod("playerConfig");
			playerConfigGetUuidMethod = playerConfigClass.getMethod("getUuid");

			available = true;
			NoPatPatClient.LOGGER.info("PatPat integration loaded");
		} catch (Exception e) {
			NoPatPatClient.LOGGER.info("PatPat not found, running standalone");
		}
	}

	public static boolean isAvailable() {
		return available;
	}

	public static void registerServerPat(LivingEntity entity, String playerName, UUID playerUuid) {
		if (!available) return;
		try {
			Object playerConfig = playerConfigOfMethod.invoke(null, playerName, playerUuid);
			Object patPacket = patPacketConstructor.newInstance(entity, playerConfig, net.minecraft.client.Minecraft.getInstance().player, false);
			registerServerPacketMethod.invoke(null, patPacket);
		} catch (Exception e) {
			NoPatPatClient.LOGGER.error("Failed to register server pat", e);
		}
	}

	public static void extractPatPacketInfo(Object packet, BiConsumer<Entity, UUID> consumer) {
		if (!available) return;
		try {
			Entity entity = (Entity) patPacketPattedEntityMethod.invoke(packet);
			Object playerConfig = patPacketPlayerConfigMethod.invoke(packet);
			UUID uuid = (UUID) playerConfigGetUuidMethod.invoke(playerConfig);
			consumer.accept(entity, uuid);
		} catch (Exception e) {
			NoPatPatClient.LOGGER.error("Failed to extract pat info", e);
		}
	}
}
