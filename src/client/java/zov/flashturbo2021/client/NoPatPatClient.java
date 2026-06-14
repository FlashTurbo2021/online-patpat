package zov.flashturbo2021.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.UUID;

import zov.flashturbo2021.client.relay.WebSocketRelayManager;

public class NoPatPatClient implements ClientModInitializer {
	public static final Logger LOGGER = LoggerFactory.getLogger("no-pat-pat");

	@Override
	public void onInitializeClient() {
		LOGGER.info("No Pat Pat (PatP2P) initialized");
		ConfigManager.load();
		CommandHandler.register();

		// Auto-apply config on startup if PatPat is available
		if (ConfigManager.isEnabled() && PatPatConfigHelper.isAvailable()) {
			PatPatConfigHelper.applyMode(ConfigManager.getMode());
			LOGGER.info("Auto-applied PatPat mode on startup: {}", ConfigManager.getMode());
		}

		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			if (client.player == null) return;
			ServerData serverData = Minecraft.getInstance().getCurrentServer();
			if (serverData == null) return;
			LOGGER.info("Connected to server: {}", serverData.ip);

			// Auto-apply config when joining a server
			if (ConfigManager.isEnabled() && PatPatConfigHelper.isAvailable()) {
				PatPatConfigHelper.applyMode(ConfigManager.getMode());
				LOGGER.info("Auto-applied PatPat mode on server join: {}", ConfigManager.getMode());
			}
		});

		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			LOGGER.info("Disconnected from server");
			WebSocketRelayManager.disconnect();
		});

	}
}
