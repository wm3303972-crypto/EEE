package de.example.advancedmute;

import java.util.UUID;

/** Immutable persisted mute state. expiresAt == 0 represents a permanent mute. */
public record MuteRecord(UUID playerId, String playerName, String moderator, String reason,
                         long startedAt, long expiresAt) {
    public boolean isPermanent() { return expiresAt == 0L; }
    public boolean isExpired(long now) { return !isPermanent() && expiresAt <= now; }
    public long remainingMillis(long now) { return isPermanent() ? -1L : Math.max(0L, expiresAt - now); }
}
