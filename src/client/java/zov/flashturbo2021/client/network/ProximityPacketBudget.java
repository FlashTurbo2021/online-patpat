package zov.flashturbo2021.client.network;

/** Smooths actual vanilla packet cost using monotonic time; never queues pats. */
public final class ProximityPacketBudget {
    private static final long NANOS_PER_PACKET = 50_000_000L; // 20 vanilla packets/s
    private static final long MIN_INTERVAL = 250_000_000L;
    private long nextAllowed;
    private boolean sent;

    public boolean tryAcquire(int packetCount, long now) {
        if (packetCount <= 0 || packetCount > 40 || (sent && now - nextAllowed < 0)) return false;
        nextAllowed = now + Math.max(MIN_INTERVAL, packetCount * NANOS_PER_PACKET);
        sent = true;
        return true;
    }

    public void reset() {
        sent = false;
    }
}
