package de.example.advancedmute.command;

import de.example.advancedmute.*;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

public final class MuteCommand implements CommandExecutor {
    private final AdvancedMute plugin;
    public MuteCommand(AdvancedMute plugin) { this.plugin = plugin; }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("advancedmute.mute")) { plugin.getMessages().send(sender, "no-permission"); return true; }
        if (args.length < 1) return false;
        OfflinePlayer target = CommandUtil.findPlayer(args[0]);
        if (target.getUniqueId() == null || (!target.isOnline() && !target.hasPlayedBefore())) {
            plugin.getMessages().send(sender, "player-not-found"); return true;
        }
        if (sender instanceof Player p && p.getUniqueId().equals(target.getUniqueId())) {
            plugin.getMessages().send(sender, "self-mute"); return true;
        }
        if (plugin.getMuteManager().isMuted(target.getUniqueId())) { plugin.getMessages().send(sender, "already-muted"); return true; }
        String reason = CommandUtil.reason(args, 1, plugin);
        String name = target.getName() == null ? args[0] : target.getName();
        plugin.getMuteManager().mute(target.getUniqueId(), name, CommandUtil.actor(sender, plugin), reason, null);
        plugin.getMessages().send(sender, "mute-success", "player", name, "reason", reason);
        Player online = target.getPlayer();
        if (online != null) plugin.getMessages().send(online, "muted-permanent", "reason", reason);
        return true;
    }
}
