package uz.sentinel.engine.command.commands;

import uz.sentinel.engine.SentinelAPI;
import uz.sentinel.engine.command.BuildableCommand;
import uz.sentinel.engine.platform.api.manager.cloud.CloudPlatformCommandArguments;
import uz.sentinel.engine.platform.api.sender.Sender;
import net.kyori.adventure.text.Component;
import org.incendo.cloud.CommandManager;

/** Sentinel Suite version reply: name, version, author, server and a few live numbers. Never checks for updates. */
public class SentinelVersion implements BuildableCommand {
    public static void checkForUpdatesAsync(Sender sender) {
        var plugin = (uz.sentinel.ac.SentinelPlugin) uz.sentinel.engine.platform.bukkit.SentinelACBukkitLoaderPlugin.LOADER;
        var lines = new java.util.ArrayList<String>();
        lines.add("&8&m        &r &bSentinelAC &f" + plugin.getPluginMeta().getVersion() + " &8&m        ");
        lines.add("&7Muallif: &f" + String.join(", ", plugin.getPluginMeta().getAuthors()));
        boolean folia = classExists("io.papermc.paper.threadedregions.RegionizedServer");
        lines.add("&7Server: &f" + (folia ? "Folia" : org.bukkit.Bukkit.getName()) + " " + org.bukkit.Bukkit.getMinecraftVersion());
        lines.add("&7Dvigatel: &f" + SentinelAPI.INSTANCE.getExternalAPI().getSentinelVersion());
        if (plugin.bridge() != null) {
            lines.add("&7Tekshirilgan hodisalar: &f" + plugin.bridge().processed());
            lines.add("&7Navbatda / tashlangan: &f" + plugin.bridge().queued() + " / " + plugin.bridge().dropped());
        }
        if (sender.getNativeSender() instanceof org.bukkit.command.CommandSender bukkit) {
            for (String line : lines) bukkit.sendMessage(uz.sentinel.ac.utils.ColorUtil.color(line));
        } else {
            for (String line : lines) sender.sendMessage(Component.text(line.replaceAll("&[0-9a-fk-or]", "")));
        }
    }
    private static boolean classExists(String name) {
        try { Class.forName(name); return true; } catch (ClassNotFoundException e) { return false; }
    }
    @Override public void register(CommandManager<Sender> manager, CloudPlatformCommandArguments arguments) {
        manager.command(manager.commandBuilder("sac", "sentinel", "sentinelac")
                .literal("version").permission("sentinel.version")
                .handler(context -> checkForUpdatesAsync(context.sender())));
    }
}
