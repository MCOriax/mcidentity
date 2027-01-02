package io.github.mcoriax.mcidentity.common.db;

import io.github.mcoriax.mcidentity.api.model.PlayerStats;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

/** Who wears which identity key. The unique {@code worn_by} column holds a player to one key. */
final class SqlKeyRows {

    private SqlKeyRows() {
    }

    static void insert(Connection conn, UUID keyUuid, PlayerStats stats) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("INSERT INTO identity_keys (key_uuid, stat_points, energy, "
                + "health, food, strength, defense, wisdom, luck, agility, resilience) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)")) {
            ps.setString(1, keyUuid.toString());
            SqlPlayerRows.bindStats(ps, 2, stats);
            ps.executeUpdate();
        }
    }

    static Optional<UUID> wornBy(Connection conn, UUID playerUuid) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT key_uuid FROM identity_keys WHERE worn_by = ?")) {
            ps.setString(1, playerUuid.toString());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(UUID.fromString(rs.getString(1))) : Optional.empty();
            }
        }
    }

    static boolean wear(Connection conn, UUID playerUuid, UUID keyUuid) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE identity_keys SET worn_by = ? WHERE key_uuid = ? AND worn_by IS NULL")) {
            ps.setString(1, playerUuid.toString());
            ps.setString(2, keyUuid.toString());
            return ps.executeUpdate() == 1;
        }
    }

    static Optional<UUID> unwear(Connection conn, UUID playerUuid) throws SQLException {
        Optional<UUID> worn = wornBy(conn, playerUuid);
        if (worn.isEmpty()) {
            return worn;
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE identity_keys SET worn_by = NULL WHERE key_uuid = ? AND worn_by = ?")) {
            ps.setString(1, worn.get().toString());
            ps.setString(2, playerUuid.toString());
            // Another server may have taken it off in between.
            return ps.executeUpdate() == 1 ? worn : Optional.empty();
        }
    }
}
