package uz.sentinel.ac;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import static org.junit.jupiter.api.Assertions.*;

/** 3.0.0 layout: Folia flag and sentinel.ac.* names that grant the engine's sentinel.* nodes. */
class PluginYmlTest {
    @Test void foliaAndSuitePermissions() throws Exception {
        YamlConfiguration y = new YamlConfiguration();
        y.options().pathSeparator('/');
        try (var in = new InputStreamReader(Objects.requireNonNull(getClass().getResourceAsStream("/plugin.yml")), StandardCharsets.UTF_8)) {
            y.load(in);
        }
        assertTrue(y.getBoolean("folia-supported"));
        assertTrue(y.getBoolean("permissions/sentinel.ac.admin/children/sentinel.admin"));
        for (String a : new String[]{"help", "version", "reload", "alerts", "history", "info"}) {
            assertTrue(y.getBoolean("permissions/sentinel.ac." + a + "/children/sentinel." + a), a);
            assertTrue(y.getBoolean("permissions/sentinel.ac.admin/children/sentinel.ac." + a), a);
        }
        assertEquals("false", String.valueOf(y.get("permissions/sentinel.ac.bypass/default")));
        assertTrue(y.getBoolean("permissions/sentinel.ac.bypass/children/sentinel.exempt"));
    }
}
