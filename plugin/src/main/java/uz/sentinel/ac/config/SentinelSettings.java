package uz.sentinel.ac.config;

import org.bukkit.configuration.file.YamlConfiguration;

/** Validated immutable snapshot. A failed reload never publishes half a configuration. */
public record SentinelSettings(boolean limiterEnabled, int placements, int breaks, int anchors,
        int queueCapacity, int eventsPerTick, int recentCapacity, long alertCooldownMillis,
        boolean logEnabled, int logFileBytes, int logFiles, String prefix, String alert, String noPermission) {

    public static SentinelSettings read(YamlConfiguration c) {
        int schema = integer(c, "schema-version", 1, AcConfigMigration.SCHEMA);
        return new SentinelSettings(
                bool(c, "exploits.crystal-limiter.enabled"),
                integer(c, "exploits.crystal-limiter.max-crystals-per-second", 1, 1000),
                integer(c, "exploits.crystal-limiter.max-breaks-per-second", 1, 1000),
                integer(c, "exploits.crystal-limiter.max-anchors-per-second", 1, 1000),
                integer(c, "diagnostics.queue-capacity", 64, 65536),
                integer(c, "diagnostics.events-per-tick", 1, 1000),
                integer(c, "diagnostics.recent-capacity", 32, 10000),
                integer(c, "diagnostics.alert-cooldown-ms", 100, 60000),
                bool(c, "diagnostics.log-enabled"),
                integer(c, "diagnostics.log-file-size-bytes", 65536, 52428800),
                integer(c, "diagnostics.log-file-count", 1, 10),
                text(c, "prefix"), text(c, "messages.alert"), text(c, "messages.no-permission"));
    }

    private static boolean bool(YamlConfiguration c, String key) {
        Object value = c.get(key);
        if (!(value instanceof Boolean b)) throw new IllegalArgumentException(key + " must be true or false");
        return b;
    }

    private static int integer(YamlConfiguration c, String key, int min, int max) {
        Object value = c.get(key);
        if (!(value instanceof Number n) || !Double.isFinite(n.doubleValue())
                || n.doubleValue() != n.longValue() || n.longValue() < min || n.longValue() > max) {
            throw new IllegalArgumentException(key + " must be an integer in [" + min + ", " + max + "]");
        }
        return n.intValue();
    }

    private static String text(YamlConfiguration c, String key) {
        Object value = c.get(key);
        if (!(value instanceof String s) || s.length() > 2048) throw new IllegalArgumentException(key + " must be text <= 2048 characters");
        return s;
    }
}
