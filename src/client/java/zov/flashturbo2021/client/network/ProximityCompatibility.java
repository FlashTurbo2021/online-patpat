package zov.flashturbo2021.client.network;

import me.enderkill98.proxlib.ProxPacketIdentifier;
import me.enderkill98.proxlib.client.ProxLib;
import net.lopymine.patpat.client.packet.PatPatClientPacketManager;
import net.lopymine.patpat.client.packet.PatPatClientProxLibManager;
import net.lopymine.patpat.compat.flashback.FlashbackManager;
import net.lopymine.patpat.compat.replaymod.ReplayModManager;
import net.lopymine.patpat.packet.s2c.PatEntityS2CPacketV2;
import zov.flashturbo2021.client.RemoteStyleManager;

/** PatPat 1.3.1/26.1 ships empty ProxLib registration/send methods. */
public final class ProximityCompatibility {
    private static boolean registered;
    private ProximityCompatibility() {}

    public static void register() {
        if (registered) return;
        registered = true;
        ProxLib.addHandlerFor(ProxPacketIdentifier.of(2, 0), (player, id, data) -> {
            if (!PatPatClientProxLibManager.isEnabled()) return;
            int entityId = 0;
            for (int offset = 0; offset < data.length && offset < 5; offset++) {
                int value = data[offset] & 255;
                entityId |= (value & 127) << (offset * 7);
                if ((value & 128) == 0) {
                    RemoteStyleManager.putRemoteStyle(player.getUUID(), ProximityPatCodec.decodeStyle(data));
                    PatPatClientPacketManager.handlePatting(new PatEntityS2CPacketV2(entityId, player.getId()),
                            FlashbackManager.isInReplay() || ReplayModManager.isInReplay());
                    return;
                }
            }
        });
    }
}
