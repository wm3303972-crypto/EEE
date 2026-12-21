package de.example.advancedmute.command;

import de.example.advancedmute.AdvancedMute;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.UUID;

final class CommandUtil {
    private CommandUtil() {}
    static String actor(CommandSender sender, AdvancedMute plugin) {
        return sender instanceof Player p ? p.getName() : plugin.getMessages().plain("console-name");
    }
    static OfflinePlayer findPlayer(String name) {
        Player online = Bukkit.getPlayerExact(name);
        if (online != null) return online;
        return Bukkit.getOfflinePlayer(name);
    }
    static String reason(String[] args, int start, AdvancedMute plugin) {
        if (args.length <= start) return plugin.getMessages().plain("default-reason");
        return String.join(" ", java.util.Arrays.copyOfRange(args, start, args.length));
    }
}
