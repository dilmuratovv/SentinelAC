package uz.sentinel.ac;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.YamlConfiguration;
import uz.sentinel.engine.platform.bukkit.SentinelACBukkitLoaderPlugin;
import uz.sentinel.ac.compatibility.ServerCompatibility;
import uz.sentinel.ac.config.AcConfigMigration;
import uz.sentinel.ac.config.PunishmentMigration;
import uz.sentinel.ac.config.SentinelSettings;
import uz.sentinel.ac.integration.EngineIntegration;
import java.io.File;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Level;

public final class SentinelPlugin extends SentinelACBukkitLoaderPlugin {
    private volatile SentinelSettings settings;
    private SentinelBridge bridge;
    private EngineIntegration engine;
    private final AtomicBoolean reloading = new AtomicBoolean();

    @Override public void onEnable() {
        try {
            String version = Bukkit.getMinecraftVersion();
            if (!ServerCompatibility.supports(version)) {
                if (!ServerCompatibility.newerThanTested(version) || !allowUntestedVersions()) {
                    throw new IllegalStateException("This JAR supports Paper " + ServerCompatibility.range() + "; found " + version
                            + (ServerCompatibility.newerThanTested(version) ? " (compatibility.allow-untested-versions: true starts it anyway)" : ""));
                }
                getLogger().severe("Paper " + version + " is newer than every tested version (" + ServerCompatibility.range()
                        + "). Starting anyway because compatibility.allow-untested-versions is true. Update SentinelAC as soon as a tested build exists.");
            }
            AcConfigMigration.run(new File(getDataFolder(), "config.yml").toPath(), getLogger());
            saveDefaultConfig();
            migratePunishments();
            settings = readSettings();
            bridge = new SentinelBridge(this, settings);
            super.onEnable();
            engine = new EngineIntegration(this, bridge::offer);
            bridge.start();
            getLogger().info("Sentinel ready: Paper " + Bukkit.getMinecraftVersion() + ", SentinelAC " + engine.version() + ". Channel policy is not a full mod scan.");
        } catch (Exception | LinkageError e) {
            getLogger().log(Level.SEVERE, "Sentinel startup failed; protection is NOT ready", e);
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    private boolean allowUntestedVersions() {
        File file = new File(getDataFolder(), "config.yml");
        return file.isFile() && YamlConfiguration.loadConfiguration(file).getBoolean("compatibility.allow-untested-versions", false);
    }

    /** Older punishments.yml files have no group for the Sentinel checks, which would leave them disabled. */
    private void migratePunishments() {
        try (var input = getResource("sentinel-punishments.yml")) {
            if (input == null) throw new IllegalStateException("sentinel-punishments.yml is missing from the JAR");
            String bundled = new String(input.readAllBytes(), StandardCharsets.UTF_8);
            var added = PunishmentMigration.migrate(new File(getDataFolder(), "punishments.yml").toPath(), bundled,
                    "before-" + getPluginMeta().getVersion());
            if (!added.isEmpty()) getLogger().info("punishments.yml: added groups " + added + " for the new Sentinel checks (backup kept).");
        } catch (Exception e) {
            getLogger().log(Level.WARNING, "Could not add the Sentinel check groups to punishments.yml; add them by hand"
                    + " from the default profile, otherwise those checks stay disabled: " + e.getMessage());
        }
    }

    public SentinelSettings readSettings() throws Exception {
        YamlConfiguration candidate = new YamlConfiguration();
        candidate.load(new File(getDataFolder(), "config.yml"));
        try (var reader = new InputStreamReader(Objects.requireNonNull(getResource("config.yml")), StandardCharsets.UTF_8)) {
            candidate.setDefaults(YamlConfiguration.loadConfiguration(reader));
        }
        return SentinelSettings.read(candidate);
    }

    public CompletableFuture<Boolean> reloadSettings() {
        if (!reloading.compareAndSet(false, true)) return CompletableFuture.failedFuture(new IllegalStateException("Reload already running"));
        try {
            SentinelSettings candidate = readSettings();
            if (candidate.queueCapacity() != settings.queueCapacity() || candidate.recentCapacity() != settings.recentCapacity()
                    || candidate.logEnabled() != settings.logEnabled() || candidate.logFileBytes() != settings.logFileBytes()
                    || candidate.logFiles() != settings.logFiles()) {
                throw new IllegalArgumentException("Diagnostic buffer/log size changes require a restart");
            }
            CompletableFuture<Boolean> result = new CompletableFuture<>();
            engine.reload().whenComplete((success, failure) -> {
                if (!isEnabled()) {
                    reloading.set(false);
                    result.complete(false);
                    return;
                }
                getServer().getGlobalRegionScheduler().run(this, task -> {
                    try {
                        if (failure != null) result.completeExceptionally(failure);
                        else if (!Boolean.TRUE.equals(success)) result.complete(false);
                        else {
                            settings = candidate;
                            bridge.reloaded();
                            result.complete(true);
                        }
                    } finally { reloading.set(false); }
                });
            });
            return result;
        } catch (Exception e) {
            reloading.set(false);
            return CompletableFuture.failedFuture(e);
        }
    }

    @Override public void onDisable() {
        if (engine != null) { engine.close(); engine = null; }
        if (bridge != null) { bridge.close(); bridge = null; }
        super.onDisable();
    }
    public SentinelSettings settings() { return settings; }
    public SentinelBridge bridge() { return bridge; }
    public EngineIntegration engine() { return engine; }
}
