package de.example.advancedmute;

import de.example.advancedmute.command.MuteCommand;
import de.example.advancedmute.command.UnmuteCommand;
import de.example.advancedmute.command.TempMuteCommand;
import de.example.advancedmute.command.TempUnmuteCommand;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public final class AdvancedMute extends JavaPlugin {
    private Database database;
    private MuteManager muteManager;
    private Messages messages;

    @Override public void onEnable() {
        messages = new Messages(this);
        try {
            if (!getDataFolder().exists() && !getDataFolder().mkdirs())
                throw new IllegalStateException("Plugin-Verzeichnis konnte nicht erstellt werden.");
            database = new Database(new File(getDataFolder(), "mutes.db"), getLogger());
            muteManager = new MuteManager(this, database);
            muteManager.load();
        } catch (Exception ex) {
            getLogger().severe("AdvancedMute konnte die Datenbank nicht laden: " + ex.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        getServer().getPluginManager().registerEvents(new ChatListener(this), this);
        getCommand("mute").setExecutor(new MuteCommand(this));
        getCommand("unmute").setExecutor(new UnmuteCommand(this));
        getCommand("tempmute").setExecutor(new TempMuteCommand(this));
        getCommand("tempunmute").setExecutor(new TempUnmuteCommand(this));

        Bukkit.getScheduler().runTaskTimer(this, muteManager::expireMutes, 20L, 20L);
        setupVoiceChat();
        getLogger().info("AdvancedMute wurde aktiviert. Aktive Mutes: " + muteManager.all().size());
    }

    private void setupVoiceChat() {
        if (!Bukkit.getPluginManager().isPluginEnabled("voicechat")) {
            getLogger().info("Simple Voice Chat nicht gefunden; Text-Mutes sind aktiv.");
            return;
        }
        try {
            Class<?> integration = Class.forName("de.example.advancedmute.voice.VoiceChatIntegration");
            integration.getConstructor(AdvancedMute.class).newInstance(this);
            getLogger().info("Simple Voice Chat Integration aktiviert.");
        } catch (ReflectiveOperationException ex) {
            getLogger().severe("Simple Voice Chat erkannt, Integration konnte nicht initialisiert werden: " + ex.getMessage());
        }
    }

    @Override public void onDisable() { if (database != null) database.close(); }
    public MuteManager getMuteManager() { return muteManager; }
    public Messages getMessages() { return messages; }
}
