package de.example.advancedmute.voice;

import de.example.advancedmute.AdvancedMute;
import de.maxhenkel.voicechat.api.BukkitVoicechatService;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.MicrophonePacketEvent;

/** Optional Simple Voice Chat bridge. This class is loaded only when voicechat is installed. */
public final class VoiceChatIntegration implements VoicechatPlugin {
    private final AdvancedMute plugin;

    public VoiceChatIntegration(AdvancedMute plugin) {
        this.plugin = plugin;
        BukkitVoicechatService service = plugin.getServer().getServicesManager().load(BukkitVoicechatService.class);
        if (service == null) throw new IllegalStateException("BukkitVoicechatService ist nicht verfügbar.");
        service.registerPlugin(this);
    }

    @Override public String getPluginId() { return "advancedmute"; }

    @Override public void registerEvents(EventRegistration registration) {
        registration.registerEvent(MicrophonePacketEvent.class, event -> {
            if (event.getSenderConnection() == null || event.getSenderConnection().getPlayer() == null) return;
            java.util.UUID sender = event.getSenderConnection().getPlayer().getUuid();
            Object bukkitPlayer = event.getSenderConnection().getPlayer().getPlayer();
            if (bukkitPlayer instanceof org.bukkit.entity.Player player
                    && player.hasPermission("advancedmute.bypass")) return;
            if (plugin.getMuteManager().isMuted(sender)) event.cancel();
        }, 1000);
    }
}
