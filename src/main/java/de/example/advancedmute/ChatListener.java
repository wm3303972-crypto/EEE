package de.example.advancedmute;

import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

public final class ChatListener implements Listener {
    private final AdvancedMute plugin;
    public ChatListener(AdvancedMute plugin) { this.plugin = plugin; }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onChat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        if (player.hasPermission("advancedmute.bypass")) return;
        MuteRecord mute = plugin.getMuteManager().get(player.getUniqueId());
        if (mute == null) return;
        event.setCancelled(true);
        long now = System.currentTimeMillis();
        if (mute.isExpired(now)) return;
        if (mute.isPermanent()) plugin.getMessages().send(player, "muted-permanent", "reason", mute.reason());
        else plugin.getMessages().send(player, "muted-chat-reminder", "reason", mute.reason(),
                "time", MuteManager.formatRemaining(mute.remainingMillis(now)));
    }
}
