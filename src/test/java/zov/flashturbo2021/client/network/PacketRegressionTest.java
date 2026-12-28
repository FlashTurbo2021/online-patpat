package zov.flashturbo2021.client.network;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.util.Arrays;

public class PacketRegressionTest {
    public static void main(String[] args) throws Exception {
        int checks = 0;
        var session = java.util.UUID.fromString("01000000-0000-0000-0000-000000000001");
        var world = java.util.UUID.fromString("02000000-0000-0000-0000-000000000002");
        var remote = java.util.UUID.fromString("03000000-0000-0000-0000-000000000003");
        require(zov.flashturbo2021.client.style.PatAuthor.isLocal(session, world, session), "session author on offline/proxy server");
        require(zov.flashturbo2021.client.style.PatAuthor.isLocal(world, world, session), "world author");
        require(!zov.flashturbo2021.client.style.PatAuthor.isLocal(remote, world, session), "remote author stays remote");
        require(!zov.flashturbo2021.client.style.PatAuthor.isLocal(null, world, session), "missing author stays remote");
        require(!zov.flashturbo2021.client.style.PatAuthor.isLocal(remote, null, null), "missing local identity");
        checks += 5;
        for (int entityId : new int[]{0, 127, 128, 16383, 16384, Integer.MAX_VALUE, -1}) {
            byte[] stock = ProximityPatCodec.encode(entityId, "default");
            require(stock.length <= 5, "stock VarInt size");
            require(ProximityPatCodec.decodeStyle(stock).equals("default"), "stock compatibility");
            for (String style : new String[]{"meow_meow", "metal_pipe", "patpat_loomian_ecstatic_v1_11", "tyap_tyap"}) {
                byte[] compact = ProximityPatCodec.encode(entityId, style);
                require(compact.length == stock.length + 2, "bounded extension");
                require(Arrays.equals(stock, Arrays.copyOf(compact, stock.length)), "unchanged entity ID");
                require(ProximityPatCodec.decodeStyle(compact).equals(style), "compact roundtrip");
                ByteArrayOutputStream bytes = new ByteArrayOutputStream();
                bytes.write(stock);
                new DataOutputStream(bytes).writeUTF(style);
                require(ProximityPatCodec.decodeStyle(bytes.toByteArray()).equals(style), "legacy receiver");
                require(compact.length < bytes.size(), "less traffic than legacy");
                checks += 5;
            }
            checks += 2;
        }
        for (byte[] malformed : new byte[][]{ {}, {(byte)128}, {1, 0}, {1, 0, 65},
                {1, (byte)255, (byte)255}, {(byte)128,(byte)128,(byte)128,(byte)128,(byte)128,1} }) {
            require(ProximityPatCodec.decodeStyle(malformed).equals("default"), "malformed input"); checks++;
        }
        var identifier = me.enderkill98.proxlib.ProxPacketIdentifier.of(2, 0);
        for (String style : new String[]{"default", "meow_meow", "patpat_loomian_ecstatic_v1_11"}) {
            byte[] stock = ProximityPatCodec.encode(12345, "default");
            ByteArrayOutputStream legacy = new ByteArrayOutputStream();
            legacy.write(stock);
            new DataOutputStream(legacy).writeUTF(style);
            byte[] compact = ProximityPatCodec.encode(12345, style);
            int before = me.enderkill98.proxlib.ProxPackets.fullyEncodeProxPacketToProxDataUnits(identifier, legacy.toByteArray()).size();
            int after = me.enderkill98.proxlib.ProxPackets.fullyEncodeProxPacketToProxDataUnits(identifier, compact).size();
            require(after < before, "real ProxLib packet reduction");
            System.out.println(style + ": vanilla packets per pat " + before + " -> " + after);
            checks++;
        }
        ProximityPacketBudget budget = new ProximityPacketBudget();
        require(budget.tryAcquire(10, 0), "first pat");
        for (long time = 1; time < 500_000_000L; time += 1_000_000L) {
            require(!budget.tryAcquire(10, time), "drop spam without extending deadline"); checks++;
        }
        require(budget.tryAcquire(10, 500_000_000L), "exact deadline");
        require(!budget.tryAcquire(41, 9_000_000_000L), "oversized cost rejected");
        require(!budget.tryAcquire(0, 9_000_000_000L), "zero cost rejected");
        budget.reset();
        require(budget.tryAcquire(5, 1), "reset");
        require(!budget.tryAcquire(5, 250_000_000L), "minimum spacing");
        require(budget.tryAcquire(5, 250_000_001L), "minimum deadline");
        // nanoTime can wrap around; subtraction must remain valid.
        budget.reset();
        require(budget.tryAcquire(10, Long.MAX_VALUE - 100), "clock wrap start");
        require(!budget.tryAcquire(10, Long.MAX_VALUE), "clock wrap throttle");
        require(budget.tryAcquire(10, Long.MIN_VALUE + 500_000_000L), "clock wrap deadline");
        System.out.println("Packet regression checks passed: " + (checks + 10));
    }
    private static void require(boolean result, String message) {
        if (!result) throw new AssertionError(message);
    }
}
