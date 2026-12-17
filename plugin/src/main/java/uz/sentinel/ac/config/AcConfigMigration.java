package uz.sentinel.ac.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Upgrades the Sentinel section of config.yml to the Sentinel Suite 3.0.0 layout (schema-version 3) by editing lines,
 * so the engine's comments and keys stay as they are. Values the admin changed are kept; the old default prefix and
 * no-permission text move to the Suite-wide ones. The previous file is kept once as config.old.yml.
 */
public final class AcConfigMigration {
    public static final int SCHEMA = 3;
    static final String OLD_PREFIX = "prefix: '&#FF416C[SENTINEL] &#E2E8F0'";
    static final String NEW_PREFIX = "prefix: '&8[&bSentinelAC&8]&r '";
    static final String OLD_NO_PERMISSION = "  no-permission: \"%prefix%Bu buyruq uchun ruxsat yo'q.\"";
    static final String NEW_NO_PERMISSION = "  no-permission: \"%prefix%&cBuning uchun ruxsatingiz yo'q.\"";
    private static final Pattern SCHEMA_LINE = Pattern.compile("(?m)^schema-version:\\s*(\\d+)\\s*$");
    private static final Pattern DEBUG_LINE = Pattern.compile("(?m)^debug:");

    private AcConfigMigration() {}

    /** The upgraded text, or null when the file is already current or has no Sentinel section. */
    public static String migrate(String text) {
        Matcher schema = SCHEMA_LINE.matcher(text);
        if (!schema.find() || Integer.parseInt(schema.group(1)) >= SCHEMA) return null;
        String out = schema.replaceFirst("schema-version: " + SCHEMA);
        if (!DEBUG_LINE.matcher(out).find()) out = out.replaceFirst("(?m)^schema-version: " + SCHEMA + "$", "schema-version: " + SCHEMA + "\ndebug: false");
        out = replaceLine(out, OLD_PREFIX, NEW_PREFIX);
        out = replaceLine(out, OLD_NO_PERMISSION, NEW_NO_PERMISSION);
        return out;
    }

    private static String replaceLine(String text, String old, String replacement) {
        return text.replaceFirst("(?m)^" + Pattern.quote(old) + "\\s*$", Matcher.quoteReplacement(replacement));
    }

    public static void run(Path config, Logger logger) {
        if (!Files.isRegularFile(config)) return;
        try {
            String text = Files.readString(config, StandardCharsets.UTF_8);
            String upgraded = migrate(text);
            if (upgraded == null) return;
            Path old = config.resolveSibling("config.old.yml");
            if (!Files.exists(old)) Files.copy(config, old);
            Path tmp = config.resolveSibling("config.yml.tmp");
            Files.writeString(tmp, upgraded, StandardCharsets.UTF_8);
            Files.move(tmp, config, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            logger.info("config.yml upgraded to the 3.0.0 layout (previous file: config.old.yml).");
        } catch (IOException | RuntimeException e) {
            logger.log(Level.WARNING, "Could not upgrade config.yml to the 3.0.0 layout; it is used as it is", e);
        }
    }
}
