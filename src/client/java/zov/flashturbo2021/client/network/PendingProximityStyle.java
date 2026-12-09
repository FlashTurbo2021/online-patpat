package zov.flashturbo2021.client.network;

/** Decode and packet handling run together on the receiving thread. */
public final class PendingProximityStyle {
    private static final ThreadLocal<String> STYLE = new ThreadLocal<>();
    private PendingProximityStyle() {}
    public static void set(String style) { STYLE.set(style); }
    public static String take() {
        String style = STYLE.get();
        STYLE.remove();
        return style;
    }
}
