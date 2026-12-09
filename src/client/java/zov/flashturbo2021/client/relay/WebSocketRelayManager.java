package zov.flashturbo2021.client.relay;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.WebSocket;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

public class WebSocketRelayManager {
    private static final Logger LOGGER = LoggerFactory.getLogger("NoPatPat/Relay");
    private static final int RECONNECT_DELAY_MS = 5000;

    private static WebSocket webSocket;
    private static boolean connected = false;
    private static boolean shouldClose = false;
    private static String currentHost;
    private static int currentPort;
    private static final HttpClient client = HttpClient.newHttpClient();

    private static final StringBuilder textBuffer = new StringBuilder();

    public static void connect(String host, int port) {
        disconnect();
        currentHost = host;
        currentPort = port;
        shouldClose = false;

        try {
            URI uri = URI.create("ws://" + host + ":" + port);
            LOGGER.info("Connecting to relay: {}", uri);

            client.newWebSocketBuilder()
                    .buildAsync(uri, new RelayListener())
                    .thenAccept(ws -> {
                        webSocket = ws;
                    })
                    .exceptionally(ex -> {
                        LOGGER.error("Failed to connect to relay {}:{}", host, port, ex);
                        scheduleReconnect();
                        return null;
                    });
        } catch (Exception e) {
            LOGGER.error("Exception connecting to relay", e);
            scheduleReconnect();
        }
    }

    public static void disconnect() {
        shouldClose = true;
        connected = false;
        if (webSocket != null) {
            try {
                webSocket.sendClose(WebSocket.NORMAL_CLOSURE, "Client disconnecting");
            } catch (Exception e) {
                LOGGER.debug("Error closing websocket: {}", e.getMessage());
            }
            webSocket = null;
        }
        LOGGER.info("Disconnected from relay");
    }

    public static boolean isConnected() {
        return connected;
    }

    private static void scheduleReconnect() {
        if (shouldClose) return;
        LOGGER.debug("Scheduling reconnect in {}ms", RECONNECT_DELAY_MS);
        CompletableFuture.delayedExecutor(RECONNECT_DELAY_MS, TimeUnit.MILLISECONDS).execute(() -> {
            if (!shouldClose && !connected && currentHost != null) {
                connect(currentHost, currentPort);
            }
        });
    }

    public static void sendPat(int targetEntityId) {
        if (!connected || webSocket == null) return;

                JsonObject json = new JsonObject();
		json.addProperty("type", "pat");
		json.addProperty("target_entity_id", targetEntityId);
		json.addProperty("style", zov.flashturbo2021.client.ConfigManager.getPatStyle());
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null) {
			json.addProperty("from", mc.player.getUUID().toString());
		}

		webSocket.sendText(json.toString(), true);
        LOGGER.debug("Sent pat to relay: target={}", targetEntityId);
    }

    private static class RelayListener implements WebSocket.Listener {
        @Override
        public void onOpen(WebSocket ws) {
            LOGGER.info("Connected to relay");
            connected = true;
            ws.request(1);
        }

        @Override
        public CompletableFuture<?> onText(WebSocket ws, CharSequence data, boolean last) {
            textBuffer.append(data);
            if (last) {
                try {
                    String message = textBuffer.toString();
                    textBuffer.setLength(0);
                    handleMessage(message);
                } catch (Exception e) {
                    LOGGER.error("Failed to handle relay message: {}", textBuffer, e);
                }
            }
            ws.request(1);
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public CompletableFuture<?> onClose(WebSocket ws, int statusCode, String reason) {
            LOGGER.info("Relay connection closed: {} - {}", statusCode, reason);
            connected = false;
            webSocket = null;
            if (!shouldClose) {
                scheduleReconnect();
            }
            return CompletableFuture.completedFuture(null);
        }

        @Override
        public void onError(WebSocket ws, Throwable error) {
            LOGGER.error("Relay connection error", error);
            connected = false;
            if (!shouldClose) {
                scheduleReconnect();
            }
        }
    }

    private static void handleMessage(String message) {
        try {
            JsonObject json = JsonParser.parseString(message).getAsJsonObject();
            String type = json.get("type").getAsString();

                        if ("pat".equals(type)) {
				int targetEntityId = json.get("target_entity_id").getAsInt();
				String fromUuid = json.has("from") ? json.get("from").getAsString() : null;
				String style = json.has("style") ? json.get("style").getAsString() : "default";
				LOGGER.debug("Received pat from relay: target={}, from={}, style={}", targetEntityId, fromUuid, style);
				PatPatRendererIntegration.registerRelayPat(targetEntityId, fromUuid, style);
			} else if ("auth_success".equals(type)) {
                LOGGER.info("Relay authenticated, room size: {}", json.get("room_size"));
            } else if ("error".equals(type)) {
                LOGGER.warn("Relay error: {}", json.get("error").getAsString());
            } else if ("auth_required".equals(type)) {
                sendAuth();
            }
        } catch (Exception e) {
            LOGGER.error("Failed to parse relay message: {}", message, e);
        }
    }

    private static void sendAuth() {
        if (!connected || webSocket == null) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        String roomName = zov.flashturbo2021.client.ConfigManager.getRoomName();
        if (roomName == null || roomName.trim().isEmpty()) {
            if (mc.getCurrentServer() != null) {
                roomName = mc.getCurrentServer().ip.toLowerCase();
                if (roomName.contains(":")) {
                    roomName = roomName.substring(0, roomName.indexOf(":"));
                }
                String[] parts = roomName.split("\\.");
                if (parts.length >= 2) {
                    roomName = parts[parts.length - 2] + "." + parts[parts.length - 1];
                }
            } else {
                roomName = "singleplayer";
            }
        }

        JsonObject json = new JsonObject();
        json.addProperty("type", "auth");
        json.addProperty("server_ip", roomName);
        json.addProperty("player_uuid", mc.player.getUUID().toString());
        json.addProperty("server_version", "1.21.1");

        webSocket.sendText(json.toString(), true);
        LOGGER.info("Sent auth to relay for room {}", roomName);
    }
}
