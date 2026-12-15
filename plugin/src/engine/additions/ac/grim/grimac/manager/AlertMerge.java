package ac.grim.grimac.manager;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Folds a burst of staff alerts for one player and one check into a single line: the first goes out at once, the
 * rest within {@link #WINDOW_MILLIS} are counted (they are still logged), and the next alert after the window shows
 * how many were folded. Called from netty threads.
 */
public final class AlertMerge {
    static final long WINDOW_MILLIS = 3000;
    private static final int MAX_ENTRIES = 4096;
    private static final Map<String, long[]> LAST = new ConcurrentHashMap<>();

    private AlertMerge() { }

    /** The MiniMessage text to send, or null when this alert is folded into the next one. */
    public static String merge(UUID player, String check, String text) {
        return merge(player, check, text, System.currentTimeMillis());
    }

    static String merge(UUID player, String check, String text, long now) {
        if (LAST.size() > MAX_ENTRIES) LAST.clear();
        String[] result = new String[1];
        LAST.compute(player + "|" + check, (key, seen) -> {
            if (seen == null) { result[0] = text; return new long[] { now, 0 }; }
            if (now - seen[0] < WINDOW_MILLIS) { seen[1]++; return seen; }
            result[0] = seen[1] > 0 ? text + " <gray>(+" + seen[1] + ")</gray>" : text;
            return new long[] { now, 0 };
        });
        return result[0];
    }
}
