package de.example.advancedmute;

import java.io.File;
import java.sql.*;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

/** SQLite access is serialized on one worker thread; startup loading is completed before commands register. */
public final class Database implements AutoCloseable {
    private final Connection connection;
    private final ExecutorService writer = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "AdvancedMute-SQLite"); t.setDaemon(true); return t;
    });
    private final Logger logger;

    public Database(File file, Logger logger) throws SQLException {
        this.logger = logger;
        this.connection = DriverManager.getConnection("jdbc:sqlite:" + file.getAbsolutePath());
        try (Statement st = connection.createStatement()) {
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS mutes (
                  uuid TEXT PRIMARY KEY, player_name TEXT NOT NULL, moderator TEXT NOT NULL,
                  reason TEXT NOT NULL, started_at INTEGER NOT NULL, expires_at INTEGER NOT NULL
                )
                """);
            st.executeUpdate("CREATE INDEX IF NOT EXISTS idx_mutes_name ON mutes(player_name COLLATE NOCASE)");
        }
    }

    public Map<UUID, MuteRecord> loadAll() throws SQLException {
        Map<UUID, MuteRecord> result = new HashMap<>();
        try (PreparedStatement ps = connection.prepareStatement(
                "SELECT uuid, player_name, moderator, reason, started_at, expires_at FROM mutes");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                UUID id = UUID.fromString(rs.getString(1));
                result.put(id, new MuteRecord(id, rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getLong(5), rs.getLong(6)));
            }
        }
        return result;
    }

    public void save(MuteRecord mute) {
        writer.execute(() -> {
            try (PreparedStatement ps = connection.prepareStatement("""
                    INSERT INTO mutes(uuid, player_name, moderator, reason, started_at, expires_at)
                    VALUES(?, ?, ?, ?, ?, ?)
                    ON CONFLICT(uuid) DO UPDATE SET player_name=excluded.player_name,
                    moderator=excluded.moderator, reason=excluded.reason,
                    started_at=excluded.started_at, expires_at=excluded.expires_at
                    """)) {
                ps.setString(1, mute.playerId().toString()); ps.setString(2, mute.playerName());
                ps.setString(3, mute.moderator()); ps.setString(4, mute.reason());
                ps.setLong(5, mute.startedAt()); ps.setLong(6, mute.expiresAt()); ps.executeUpdate();
            } catch (SQLException ex) { logger.severe("Mute konnte nicht gespeichert werden: " + ex.getMessage()); }
        });
    }

    public void delete(UUID id) {
        writer.execute(() -> {
            try (PreparedStatement ps = connection.prepareStatement("DELETE FROM mutes WHERE uuid=?")) {
                ps.setString(1, id.toString()); ps.executeUpdate();
            } catch (SQLException ex) { logger.severe("Mute konnte nicht gelöscht werden: " + ex.getMessage()); }
        });
    }

    @Override public void close() {
        writer.shutdown();
        try {
            if (!writer.awaitTermination(5, java.util.concurrent.TimeUnit.SECONDS)) writer.shutdownNow();
            connection.close();
        } catch (Exception ex) { logger.severe("Fehler beim Schließen der SQLite-Datenbank: " + ex.getMessage()); }
    }
}
