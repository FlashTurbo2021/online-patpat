package zov.flashturbo2021.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ConfigManager {
	public static final String MODE_PACKET = "packet";
	public static final String MODE_WEBSOCKET = "websocket";

	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("no-pat-pat.json");
	private static String mode = MODE_PACKET;
	private static String websocketHost = "localhost";
	private static String roomName = "";
	private static int websocketPort = 8080;
	private static boolean enabled = true;
	private static final List<String> relayUrls = new ArrayList<>();
	private static String patStyle = "default";
	private static boolean dirty = false;

	public static void load() {
		try {
			if (Files.exists(CONFIG_PATH)) {
				String content = Files.readString(CONFIG_PATH);
				JsonObject json = JsonParser.parseString(content).getAsJsonObject();
				if (json.has("mode")) mode = json.get("mode").getAsString();
				if (json.has("websocketHost")) websocketHost = json.get("websocketHost").getAsString();
				if (json.has("websocketPort")) websocketPort = json.get("websocketPort").getAsInt();
				if (json.has("roomName")) roomName = json.get("roomName").getAsString();
				if (json.has("enabled")) enabled = json.get("enabled").getAsBoolean();
				if (json.has("patStyle")) patStyle = json.get("patStyle").getAsString();
				if (json.has("relayUrls")) {
					JsonArray array = json.getAsJsonArray("relayUrls");
					relayUrls.clear();
					for (int i = 0; i < array.size(); i++) {
						relayUrls.add(array.get(i).getAsString());
					}
				}
			} else {
				save();
			}
		} catch (Exception e) {
			NoPatPatClient.LOGGER.error("Failed to load config", e);
		}
	}

	public static void save() {
		try {
			JsonObject json = new JsonObject();
			json.addProperty("mode", mode);
			json.addProperty("websocketHost", websocketHost);
			json.addProperty("websocketPort", websocketPort);
			json.addProperty("roomName", roomName);
			json.addProperty("enabled", enabled);
			json.addProperty("patStyle", patStyle);
			JsonArray array = new JsonArray();
			for (String url : relayUrls) array.add(url);
			json.add("relayUrls", array);
			Files.writeString(CONFIG_PATH, json.toString());
			dirty = false;
		} catch (Exception e) {
			NoPatPatClient.LOGGER.error("Failed to save config", e);
		}
	}

	public static String getMode() {
		return mode;
	}

	public static void setMode(String newMode) {
		if (!mode.equals(newMode)) {
			mode = newMode;
			dirty = true;
		}
	}

	public static String getWebsocketHost() {
		return websocketHost;
	}

	public static void setWebsocketHost(String host) {
		if (!websocketHost.equals(host)) {
			websocketHost = host;
			dirty = true;
		}
	}

	public static int getWebsocketPort() {
		return websocketPort;
	}

	public static void setWebsocketPort(int port) {
		if (websocketPort != port) {
			websocketPort = port;
			dirty = true;
		}
	}

	public static boolean isEnabled() {
		return enabled;
	}

	public static void setEnabled(boolean value) {
		if (enabled != value) {
			enabled = value;
			dirty = true;
		}
	}

	public static String getRoomName() {
		return roomName;
	}

	public static void setRoomName(String name) {
		if (name == null) name = "";
		if (!roomName.equals(name)) {
			roomName = name;
			dirty = true;
		}
	}

	public static List<String> getRelayUrls() {
		return new ArrayList<>(relayUrls);
	}

	public static void setRelayUrls(List<String> urls) {
		relayUrls.clear();
		relayUrls.addAll(urls);
		dirty = true;
	}

	public static boolean isDirty() {
		return dirty;
	}

	public static void markClean() {
		dirty = false;
	}

	public static String getPatStyle() {
		return patStyle;
	}

	public static void setPatStyle(String style) {
		if (style == null) style = "default";
		if (!patStyle.equals(style)) {
			patStyle = style;
			dirty = true;
		}
	}

	public static Path getConfigPath() {
		return CONFIG_PATH;
	}
}
