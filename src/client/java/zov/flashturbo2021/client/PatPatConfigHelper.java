package zov.flashturbo2021.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

public class PatPatConfigHelper {
    private static final Logger LOGGER = LoggerFactory.getLogger("NoPatPat");
    private static boolean initialized = false;
    private static boolean available = false;

    private static Class<?> clientConfigClass;
    private static Object clientConfigInstance;

    private static Object proximityPacketsConfig;
    private static Object relayConfig;

    private static Method setProximityPacketsEnabled;
    private static Method setBlacklist;
    private static Method setMaxPacketsPerSecond;
    private static Method setRelayEnabled;
    private static Method setRelayUrls;
    private static Method rewriteServersList;
    private static Class<?> whitelistClass;

    public static boolean isAvailable() {
        if (!initialized) init();
        return available;
    }

    public static void init() {
        if (initialized) return;
        initialized = true;

        try {
            clientConfigClass = Class.forName("net.lopymine.patpat.client.config.PatPatClientConfig");
            LOGGER.info("[NoPatPat] Found PatPatClientConfig class");

            // Log all declared methods for debugging
            StringBuilder methods = new StringBuilder();
            for (Method m : clientConfigClass.getDeclaredMethods()) {
                if (methods.length() > 0) methods.append(" ");
                methods.append(m.getName()).append("(");
                Class<?>[] params = m.getParameterTypes();
                for (int i = 0; i < params.length; i++) {
                    if (i > 0) methods.append(",");
                    methods.append(params[i].getSimpleName());
                }
                methods.append(")");
            }
            LOGGER.info("[NoPatPat] Methods in PatPatClientConfig: {}", methods);

            // Log all declared fields for debugging
            StringBuilder fields = new StringBuilder();
            for (Field f : clientConfigClass.getDeclaredFields()) {
                if (fields.length() > 0) fields.append(" ");
                fields.append(f.getName()).append(":").append(f.getType().getSimpleName());
            }
            LOGGER.info("[NoPatPat] Fields in PatPatClientConfig: {}", fields);

            // Get singleton instance
            Method getInstance = clientConfigClass.getDeclaredMethod("getInstance");
            clientConfigInstance = getInstance.invoke(null);
            LOGGER.info("[NoPatPat] Got PatPatClientConfig instance");

            // proximityPacketsConfig - getter exists in runtime
            proximityPacketsConfig = getViaMethodOrField("getProximityPacketsConfig", "proximityPacketsConfig");
            if (proximityPacketsConfig == null) {
                LOGGER.error("[NoPatPat] Could not get proximityPacketsConfig");
                return;
            }
            LOGGER.info("[NoPatPat] proximityPacketsConfig class: {}", proximityPacketsConfig.getClass().getName());

            // relayConfig - getter missing in runtime, try field directly
            relayConfig = getViaMethodOrField("getRelayConfig", "relayConfig");
            if (relayConfig != null) {
                LOGGER.info("[NoPatPat] relayConfig class: {}", relayConfig.getClass().getName());
            } else {
                LOGGER.warn("[NoPatPat] relayConfig is null - field may not exist in this PatPat version");
            }

            // Cache methods on proximityPacketsConfig
            Class<?> proxClass = proximityPacketsConfig.getClass();
            setProximityPacketsEnabled = findMethod(proxClass, "setProximityPacketsEnabled", boolean.class);
            setBlacklist = findMethod(proxClass, "setBlacklist", boolean.class);
            setMaxPacketsPerSecond = findMethod(proxClass, "setMaxPacketsPerSecond", int.class);

            // Cache methods on relayConfig
            if (relayConfig != null) {
                Class<?> relayClass = relayConfig.getClass();
                setRelayEnabled = findMethod(relayClass, "setRelayEnabled", boolean.class);
                setRelayUrls = findMethod(relayClass, "setRelayUrls", List.class);
            }

            // Whitelist is a separate static class in PatPat
            try {
                whitelistClass = Class.forName("net.lopymine.patpat.client.config.list.PatPatClientProxLibServersWhitelistConfig");
                rewriteServersList = whitelistClass.getMethod("rewriteServersList", List.class);
                LOGGER.info("[NoPatPat] Found whitelist class and rewriteServersList method");
            } catch (Exception e) {
                LOGGER.warn("[NoPatPat] Whitelist class not found: {}", e.getMessage());
            }

            available = true;
            LOGGER.info("[NoPatPat] PatPat reflection initialized successfully");

        } catch (Exception e) {
            LOGGER.error("[NoPatPat] Failed to initialize PatPat reflection", e);
            available = false;
        }
    }

    private static Object getViaMethodOrField(String methodName, String fieldName) {
        try {
            Method m = clientConfigClass.getDeclaredMethod(methodName);
            return m.invoke(clientConfigInstance);
        } catch (Exception e) {
            LOGGER.info("[NoPatPat] Method {} not available, trying field {}", methodName, fieldName);
            try {
                Field f = clientConfigClass.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.get(clientConfigInstance);
            } catch (Exception ex) {
                LOGGER.warn("[NoPatPat] Field {} also not available: {}", fieldName, ex.getMessage());
                return null;
            }
        }
    }

    private static Method findMethod(Class<?> clazz, String name, Class<?>... paramTypes) {
        try {
            Method m = clazz.getDeclaredMethod(name, paramTypes);
            m.setAccessible(true);
            LOGGER.info("[NoPatPat] Found method {} in {}", name, clazz.getName());
            return m;
        } catch (NoSuchMethodException e) {
            LOGGER.warn("[NoPatPat] Method {} not found in {}", name, clazz.getName());
            return null;
        }
    }

    public static void applyMode(String mode) {
        if (!isAvailable()) {
            LOGGER.warn("[NoPatPat] PatPat not available, cannot apply mode");
            return;
        }
        if ("packet".equals(mode)) {
            applyMode(true, null, 0);
        } else if ("websocket".equals(mode)) {
            applyMode(false, ConfigManager.getWebsocketHost(), ConfigManager.getWebsocketPort());
        } else {
            LOGGER.warn("[NoPatPat] Unknown mode: {}", mode);
        }
    }

    public static void applyMode(boolean packetMode, String websocketHost, int websocketPort) {
        if (!isAvailable()) {
            LOGGER.warn("[NoPatPat] PatPat not available, cannot apply mode");
            return;
        }

        try {
            if (packetMode) {
                zov.flashturbo2021.client.relay.WebSocketRelayManager.disconnect();

                // Reset the flag that disables ProxLib when a server PatPat packet is received
                resetProxLibManagerFlags();

                // Packet Mode: enable proximity packets, blacklist, max 5, clear whitelist, disable native relay
                if (setProximityPacketsEnabled != null) {
                    try {
                        setProximityPacketsEnabled.invoke(proximityPacketsConfig, true);
                        LOGGER.info("[NoPatPat] Enabled proximity packets");
                    } catch (Exception e) { LOGGER.error("[NoPatPat] Error setting proximity packets", e); }
                }
                if (setBlacklist != null) {
                    try {
                        setBlacklist.invoke(proximityPacketsConfig, true);
                        LOGGER.info("[NoPatPat] Set blacklist mode");
                    } catch (Exception e) { LOGGER.error("[NoPatPat] Error setting blacklist", e); }
                }
                if (setMaxPacketsPerSecond != null) {
                    try {
                        setMaxPacketsPerSecond.invoke(proximityPacketsConfig, 5);
                        LOGGER.info("[NoPatPat] Set max packets to 5");
                    } catch (Exception e) { LOGGER.error("[NoPatPat] Error setting max packets", e); }
                }

                if (rewriteServersList != null) {
                    try {
                        rewriteServersList.invoke(null, Collections.emptyList());
                        LOGGER.info("[NoPatPat] Cleared whitelist");
                    } catch (Exception e) { LOGGER.error("[NoPatPat] Error clearing whitelist", e); }
                }

                if (setRelayEnabled != null && relayConfig != null) {
                    try {
                        setRelayEnabled.invoke(relayConfig, false);
                        LOGGER.info("[NoPatPat] Disabled native relay");
                    } catch (Exception e) { LOGGER.error("[NoPatPat] Error disabling native relay", e); }
                }
            } else {
                zov.flashturbo2021.client.relay.WebSocketRelayManager.connect(websocketHost, websocketPort);

                // WebSocket Mode: disable proximity packets, disable native relay (we use our own)
                if (setProximityPacketsEnabled != null) {
                    try {
                        setProximityPacketsEnabled.invoke(proximityPacketsConfig, false);
                        LOGGER.info("[NoPatPat] Disabled proximity packets");
                    } catch (Exception e) { LOGGER.error("[NoPatPat] Error disabling proximity packets", e); }
                }

                if (setRelayEnabled != null && relayConfig != null) {
                    try {
                        setRelayEnabled.invoke(relayConfig, false);
                        LOGGER.info("[NoPatPat] Disabled native relay");
                    } catch (Exception e) { LOGGER.error("[NoPatPat] Error disabling native relay", e); }
                }
            }

            saveConfig();
            
            // Also call reload() to ensure the internal GUI cache of PatPat updates!
            try {
                java.lang.reflect.Method reloadMethod = clientConfigClass.getMethod("reload");
                reloadMethod.invoke(clientConfigInstance);
                LOGGER.info("[NoPatPat] Reloaded config to sync GUI");
            } catch (Exception e) {
                LOGGER.warn("[NoPatPat] Could not reload PatPat config: {}", e.getMessage());
            }

        } catch (Exception e) {
            LOGGER.error("[NoPatPat] Failed to apply mode", e);
        }
    }

    private static void saveConfig() {
        try {
            Method save = clientConfigClass.getDeclaredMethod("save");
            save.invoke(clientConfigInstance);
            LOGGER.info("[NoPatPat] Saved PatPat config");
        } catch (Exception e) {
            LOGGER.error("[NoPatPat] Failed to save config", e);
        }
    }

    public static boolean isPatPatAvailable() {
        return isAvailable();
    }

    private static void resetProxLibManagerFlags() {
        try {
            Class<?> proxLibManager = Class.forName("net.lopymine.patpat.client.packet.PatPatClientProxLibManager");
            Field disabledField = proxLibManager.getDeclaredField("disabledBecauseReceivedPacketFromServer");
            disabledField.setAccessible(true);
            disabledField.setBoolean(null, false);
            LOGGER.info("[NoPatPat] Reset PatPatClientProxLibManager.disabledBecauseReceivedPacketFromServer flag");
        } catch (ClassNotFoundException e) {
            LOGGER.warn("[NoPatPat] PatPatClientProxLibManager not found, skipping flag reset");
        } catch (NoSuchFieldException e) {
            LOGGER.warn("[NoPatPat] disabledBecauseReceivedPacketFromServer field not found, skipping flag reset");
        } catch (Exception e) {
            LOGGER.warn("[NoPatPat] Failed to reset PatPatClientProxLibManager flags: {}", e.getMessage());
        }
    }
}
