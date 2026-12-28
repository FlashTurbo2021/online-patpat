package zov.flashturbo2021.client.network;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/** The entity VarInt stays compatible with stock PatPat. IDs are append-only. */
public final class ProximityPatCodec {
    private static final List<String> STYLES = List.of(
            "default", "meow_meow", "murmur", "metal_pipe", "tickle_me_v1_6",
            "piston_animation", "blahaj_no_dave", "pyatochka_patpat", "pointed_dripstone",
            "bonk_bonk_animation", "nuke-patpat", "hide_hand_1_0_0", "maceanimation",
            "pizza", "explosion_animation", "patpat_loomian_ecstatic_v1_11", "stop_i_not_pleased",
            "tyap_tyap");

    private ProximityPatCodec() {}

    public static byte[] encode(int entityId, String style) {
        byte[] varInt = new byte[5];
        int length = 0;
        do {
            int next = entityId & 127;
            entityId >>>= 7;
            varInt[length++] = (byte) (next | (entityId == 0 ? 0 : 128));
        } while (entityId != 0);
        return appendStyle(Arrays.copyOf(varInt, length), style);
    }

    public static byte[] appendStyle(byte[] original, String style) {
        int id = STYLES.indexOf(style);
        if (id <= 0) return original;
        byte[] result = Arrays.copyOf(original, original.length + 2);
        // Negative legacy string length: older addons safely ignore this extension.
        result[original.length] = (byte) 255;
        result[original.length + 1] = (byte) id;
        return result;
    }

    public static String decodeStyle(byte[] data) {
        int offset = 0;
        while (offset < data.length && offset < 5) {
            if ((data[offset++] & 128) == 0) {
                int remaining = data.length - offset;
                if (remaining == 0) return "default";
                if (remaining < 2) return "default";
                int first = data[offset] & 255;
                int second = data[offset + 1] & 255;
                if (first == 255) {
                    return remaining == 2 && second < STYLES.size() ? STYLES.get(second) : "default";
                }
                // Receive legacy addon messages, without accepting unbounded style names.
                int length = (first << 8) | second;
                if (length > 0 && length <= 64 && length == remaining - 2) {
                    String style = new String(data, offset + 2, length, StandardCharsets.UTF_8);
                    if (STYLES.contains(style)) return style;
                }
                return "default";
            }
        }
        return "default";
    }
}
