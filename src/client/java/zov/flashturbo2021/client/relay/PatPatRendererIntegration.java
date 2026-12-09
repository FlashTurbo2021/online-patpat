package zov.flashturbo2021.client.relay;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.UUID;

public class PatPatRendererIntegration {
    private static final Logger LOGGER = LoggerFactory.getLogger("NoPatPat/Renderer");

    private static boolean initialized = false;
    private static boolean available = false;

    // PatPatClientRenderer class and methods
    private static Class<?> rendererClass;
    private static Method registerServerPacketMethod;

    // PatPatClientManager class
    private static Class<?> managerClass;
    private static Method patMethod;

    // PlayerConfig class
    private static Class<?> playerConfigClass;
    private static Method playerConfigOfMethod;

    // LivingEntity and LocalPlayer references
    private static Class<?> livingEntityClass;
    private static Class<?> localPlayerClass;

    public static boolean isAvailable() {
        if (!initialized) init();
        return available;
    }

    private static void init() {
        if (initialized) return;
        initialized = true;

        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) {
                LOGGER.debug("Player not available, delaying renderer integration init");
                return;
            }

            managerClass = Class.forName("net.lopymine.patpat.client.manager.PatPatClientManager");
            playerConfigClass = Class.forName("net.lopymine.patpat.client.config.resourcepack.PlayerConfig");

            patMethod = managerClass.getMethod("pat", LivingEntity.class, playerConfigClass);

            playerConfigOfMethod = playerConfigClass.getMethod("of", String.class, UUID.class);

            // livingEntityClass = Class.forName("net.minecraft.world.entity.LivingEntity");
            // localPlayerClass = Class.forName("net.minecraft.client.player.LocalPlayer");

            available = true;
            LOGGER.info("PatPat renderer integration initialized successfully");

        } catch (ClassNotFoundException e) {
            LOGGER.warn("PatPat renderer classes not found, relay visual effects will be disabled: {}", e.getMessage(), e);
        } catch (Exception e) {
            LOGGER.error("Failed to initialize PatPat renderer integration", e);
        }
    }

	public static void registerRelayPat(int targetEntityId, String fromPlayerUuid, String style) {
		if (!isAvailable()) {
			LOGGER.debug("Renderer not available, skipping relay pat visualization");
			return;
		}

        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc.level == null || mc.player == null) {
                LOGGER.debug("Level or player not available");
                return;
            }

            Entity entity = mc.level.getEntity(targetEntityId);
            if (entity == null) {
                LOGGER.debug("Target entity {} not found in level", targetEntityId);
                return;
            }

            if (!(entity instanceof LivingEntity)) {
                LOGGER.debug("Target entity {} is not a LivingEntity", targetEntityId);
                return;
            }

            LivingEntity livingEntity = (LivingEntity) entity;
            net.minecraft.client.player.LocalPlayer localPlayer = mc.player;

            UUID fromUuid = fromPlayerUuid != null ? UUID.fromString(fromPlayerUuid) : null;
            Object playerConfig = playerConfigOfMethod.invoke(null, "RelayPlayer", fromUuid);

			// Call PatPatClientManager.pat(LivingEntity, PlayerConfig) directly
			Object patEntity = patMethod.invoke(null, livingEntity, playerConfig);

			if (patEntity != null && style != null) {
				if (patEntity instanceof zov.flashturbo2021.client.duck.StyleablePatEntity styleable) {
					styleable.setPatStyleId(style);
				}
			}

			// Locally swing the player's hand
            if (fromPlayerUuid == null || fromPlayerUuid.equals(localPlayer.getStringUUID())) {
                localPlayer.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
            }

            LOGGER.debug("Directly invoked PatPatClientManager.pat for entity {}", targetEntityId);
        } catch (Exception e) {
            LOGGER.error("Failed to register relay pat visualization", e);
        }
    }
}
