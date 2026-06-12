package evergreen.Links;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.ServerLinks;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NonNull;

import java.net.URI;

public final class EvergreenLinks extends JavaPlugin {

    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadServerLinks();
    }

    public void reloadLinks() {
        reloadConfig();
        loadServerLinks();
    }

    public void loadServerLinks() {
        ServerLinks serverLinks = Bukkit.getServer().getServerLinks();

        for (var link : serverLinks.getLinks()) {
            serverLinks.removeLink(link);
        }

        int added = 0;

        for (var entry : getConfig().getMapList("links")) {
            String name = String.valueOf(entry.get("name"));
            String url = String.valueOf(entry.get("url"));

            try {
                Component component = miniMessage.deserialize(name);

                serverLinks.addLink(
                        component,
                        URI.create(url)
                );

                added++;
            } catch (Exception ex) {
                getLogger().warning(
                        "Failed to load link '" + name + "' -> '" + url + "'"
                );
            }
        }

        getLogger().info("Loaded " + added + " server links.");
    }

    @Override
    public boolean onCommand(
            @NonNull CommandSender sender,
            Command command,
            @NonNull String label,
            String @NonNull [] args
    ) {
        if (!command.getName().equalsIgnoreCase("evergreenlinks")) {
            return false;
        }

        if (!sender.hasPermission("evergreen.links.reload")) {
            sender.sendMessage("§cNo permission.");
            return true;
        }

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            reloadLinks();
            sender.sendMessage("§aServer links reloaded.");
            return true;
        }

        sender.sendMessage("§eUsage: /evergreenlinks reload");
        return true;
    }
}