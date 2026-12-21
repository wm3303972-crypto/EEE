package de.example.advancedmute.command;

import de.example.advancedmute.*;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import java.time.Duration;

public final class TempMuteCommand implements CommandExecutor {
    private final AdvancedMute plugin;
    public TempMuteCommand(AdvancedMute plugin) { this.plugin = plugin; }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("advancedmute.tempmute")) { plugin.getMessages().send(sender, "no-permission"); return true; }
        if (args.length < 2) return false;
        Duration duration;
        try { duration = DurationParser.parse(args[1]); }
        catch (IllegalArgumentException ex) { plugin.getMessages().send(sender, "invalid-duration"); return true; }
        OfflinePlayer target = CommandUtil.findPlayer(args[0]);
        if (target.getUniqueId() == null || (!target.isOnline() && !target.hasPlayedBefore())) {
            plugin.getMessages().send(sender, "player-not-found"); return true;
        }
        if (sender instanceof Player p && p.getUniqueId().equals(target.getUniqueId())) {
            plugin.getMessages().send(sender, "self-mute"); return true;
        }
        if (plugin.getMuteManager().isMuted(target.getUniqueId())) { plugin.getMessages().send(sender, "already-muted"); return true; }
        String reason = CommandUtil.reason(args, 2, plugin);
        String name = target.getName() == null ? args[0] : target.getName();
        plugin.getMuteManager().mute(target.getUniqueId(), name, CommandUtil.actor(sender, plugin), reason, duration);
        String time = MuteManager.formatRemaining(duration.toMillis());
        plugin.getMessages().send(sender, "tempmute-success", "player", name, "time", time, "reason", reason);
        Player online = target.getPlayer();
        if (online != null) plugin.getMessages().send(online, "muted-temporary", "reason", reason, "time", time);
        return true;
    }
}
