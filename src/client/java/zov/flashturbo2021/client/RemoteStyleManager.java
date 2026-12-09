package zov.flashturbo2021.client;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class RemoteStyleManager {
    private static final Map<UUID, String> remoteStyles = new ConcurrentHashMap<>();

    public static void putRemoteStyle(UUID uuid, String style) {
        if (uuid != null && style != null) {
            remoteStyles.put(uuid, style);
        }
    }

    public static String getRemoteStyle(UUID uuid) {
        if (uuid == null) return null;
        return remoteStyles.get(uuid);
    }
}
