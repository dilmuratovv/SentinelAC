package uz.sentinel.ac.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;
import static org.junit.jupiter.api.Assertions.*;

class AcConfigMigrationTest {
    static final String OLD = "config-version: 11\n# engine comment\nschema-version: 1\n" + AcConfigMigration.OLD_PREFIX
            + "\nmessages:\n  alert: '%prefix%x'\n" + AcConfigMigration.OLD_NO_PERMISSION + "\nexploits:\n  a: 1\n";

    @Test void upgradesDefaultsAndKeepsEverythingElse() {
        String out = AcConfigMigration.migrate(OLD);
        assertTrue(out.contains("schema-version: 3\ndebug: false\n"));
        assertTrue(out.contains(AcConfigMigration.NEW_PREFIX));
        assertTrue(out.contains(AcConfigMigration.NEW_NO_PERMISSION));
        assertTrue(out.contains("config-version: 11\n# engine comment\n"), "engine part untouched");
        assertTrue(out.contains("exploits:\n  a: 1\n"));
        assertNull(AcConfigMigration.migrate(out), "already current");
    }

    @Test void keepsCustomTexts() {
        String custom = OLD.replace(AcConfigMigration.OLD_PREFIX, "prefix: '&c[AC] '").replace("schema-version: 1", "schema-version: 1\ndebug: true");
        String out = AcConfigMigration.migrate(custom);
        assertTrue(out.contains("prefix: '&c[AC] '"));
        assertTrue(out.contains("debug: true"));
        assertFalse(out.contains("debug: false"));
    }

    @Test void keepsTheOldFileOnce(@TempDir Path dir) throws Exception {
        Path config = dir.resolve("config.yml");
        Files.writeString(config, OLD);
        AcConfigMigration.run(config, Logger.getAnonymousLogger());
        assertEquals(OLD, Files.readString(dir.resolve("config.old.yml")));
        assertTrue(Files.readString(config).contains("schema-version: 3"));
        AcConfigMigration.run(config, Logger.getAnonymousLogger());
        assertEquals(OLD, Files.readString(dir.resolve("config.old.yml")));
    }
}
