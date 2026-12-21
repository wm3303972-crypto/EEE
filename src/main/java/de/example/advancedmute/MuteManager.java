package de.example.advancedmute;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.time.Duration;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.function.Consumer;

public final class MuteManager {
    private final AdvancedMute plugin;
    private final Database database;
    private final ConcurrentMap<UUID, MuteRecord> active = new ConcurrentHashMap<>();

    public MuteManager(AdvancedMute plugin, Database database) {
        this.plugin = plugin; this.database = database;
    }

    public void load() throws Exception {
        long now = System.currentTimeMillis();
        for (MuteRecord mute : database.loadAll().values()) {
            if (mute.isExpired(now)) database.delete(mute.playerId());
            else active.put(mute.playerId(), mute);
        }
    }

    public MuteRecord get(UUID id) { return active.get(id); }
    public boolean isMuted(UUID id) {
        MuteRecord mute = active.get(id);
        return mute != null && !mute.isExpired(System.currentTimeMillis());
    }
    public Collection<MuteRecord> all() { return List.copyOf(active.values()); }

    public MuteRecord mute(UUID id, String name, String moderator, String reason, Duration duration) {
        long now = System.currentTimeMillis();
        long expiry = duration == null ? 0L : Math.addExact(now, duration.toMillis());
        MuteRecord record = new MuteRecord(id, name, moderator, reason, now, expiry);
        active.put(id, record);
        database.save(record);
        return record;
    }

    public boolean unmute(UUID id, boolean temporaryOnly) {
        MuteRecord current = active.get(id);
        if (current == null || (temporaryOnly && current.isPermanent())) return false;
        if (active.remove(id, current)) { database.delete(id); return true; }
        return false;
    }

    /** Runs on the server thread; the database write is queued asynchronously. */
    public void expireMutes() {
        long now = System.currentTimeMillis();
        for (MuteRecord mute : active.values()) {
            if (mute.isExpired(now) && active.remove(mute.playerId(), mute)) {
                database.delete(mute.playerId());
                Player online = Bukkit.getPlayer(mute.playerId());
                if (online != null) plugin.getMessages().send(online, "expired-player");
                plugin.getLogger().info("Mute abgelaufen: " + mute.playerName());
            }
        }
    }

    public static String formatRemaining(long millis) {
        long seconds = Math.max(0, millis / 1000);
        long weeks = seconds / 604800; seconds %= 604800;
        long days = seconds / 86400; seconds %= 86400;
        long hours = seconds / 3600; seconds %= 3600;
        long minutes = seconds / 60; seconds %= 60;
        List<String> parts = new ArrayList<>();
        if (weeks > 0) parts.add(weeks + "w");
        if (days > 0) parts.add(days + "d");
        if (hours > 0) parts.add(hours + "h");
        if (minutes > 0) parts.add(minutes + "m");
        if (seconds > 0 || parts.isEmpty()) parts.add(seconds + "s");
        return String.join(" ", parts);
    }
}
