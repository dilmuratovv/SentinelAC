package uz.sentinel.ac.config;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class SentinelSettingsTest {
    public static YamlConfiguration config() {
        return YamlConfiguration.loadConfiguration(new InputStreamReader(
                SentinelSettingsTest.class.getResourceAsStream("/config.yml"), StandardCharsets.UTF_8));
    }
    @Test void bundledDefaultsAreComplete() {
        var s = SentinelSettings.read(config());
        assertTrue(s.limiterEnabled());
    }
    @Test void badReloadDoesNotMutatePreviousSnapshot() {
        var c = config(); var old = SentinelSettings.read(c);
        c.set("exploits.crystal-limiter.max-crystals-per-second", -1);
        assertThrows(IllegalArgumentException.class, () -> SentinelSettings.read(c));
        assertTrue(old.limiterEnabled());
    }
    @Test void rejectNegativeFractionalAndMistypedLimitsInsteadOfSilentlyDisablingEnforcement() {
        for (Object value : List.of(-1, 0, 1.5, "12", Double.NaN, 1001)) {
            var c = config(); c.set("exploits.crystal-limiter.max-crystals-per-second", value);
            assertThrows(IllegalArgumentException.class, () -> SentinelSettings.read(c));
        }
        var c = config(); c.set("exploits.crystal-limiter.enabled", "false");
        assertThrows(IllegalArgumentException.class, () -> SentinelSettings.read(c));
    }
}
