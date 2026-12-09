package zov.flashturbo2021.client.style;

import java.util.UUID;

/** Servers may assign an in-world UUID different from the authenticated session. */
public final class PatAuthor {
    private PatAuthor() {}

    public static boolean isLocal(UUID author, UUID worldPlayer, UUID sessionPlayer) {
        return author != null && (author.equals(worldPlayer) || author.equals(sessionPlayer));
    }
}
