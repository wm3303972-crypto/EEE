package de.example.advancedmute.command;

import de.example.advancedmute.*;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.*;
import org.bukkit.entity.Player;

public final class TempUnmuteCommand implements CommandExecutor {
    private final AdvancedMute plugin;
    public TempUnmuteCommand(AdvancedMute plugin) { this.plugin = plugin; }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("advancedmute.tempunmute")) { plugin.getMessages().send(sender, "no-permission"); return true; }
        if (args.length != 1) return false;
        OfflinePlayer target = CommandUtil.findPlayer(args[0]);
        if (target.getUniqueId() == null || (!target.isOnline() && !target.hasPlayedBefore())) {
            plugin.getMessages().send(sender, "player-not-found"); return true;
        }
        MuteRecord existing = plugin.getMuteManager().get(target.getUniqueId());
        if (existing == null) { plugin.getMessages().send(sender, "not-muted"); return true; }
        if (existing.isPermanent()) { plugin.getMessages().send(sender, "not-temporary"); return true; }
        plugin.getMuteManager().unmute(target.getUniqueId(), true);
        String name = target.getName() == null ? args[0] : target.getName();
        plugin.getMessages().send(sender, "tempunmute-success", "player", name);
        Player online = target.getPlayer();
        if (online != null) plugin.getMessages().send(online, "unmuted-player");
        return true;
    }
}
