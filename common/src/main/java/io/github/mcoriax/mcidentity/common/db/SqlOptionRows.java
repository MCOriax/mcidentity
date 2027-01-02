package io.github.mcoriax.mcidentity.common.db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/** The switches every server that shares the storage obeys. A missing row means off. */
final class SqlOptionRows {

    private static final String DROP_ON_DEATH = "drop_on_death";

    private SqlOptionRows() {
    }

    static boolean dropOnDeath(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT enabled FROM identity_options WHERE name = ?")) {
            ps.setString(1, DROP_ON_DEATH);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getBoolean(1);
            }
        }
    }

    static void dropOnDeath(Connection conn, boolean enabled) throws SQLException {
        if (write(conn, "UPDATE identity_options SET enabled = ? WHERE name = ?", enabled) == 0) {
            write(conn, "INSERT INTO identity_options (enabled, name) VALUES (?, ?)", enabled);
        }
    }

    private static int write(Connection conn, String sql, boolean enabled) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, enabled);
            ps.setString(2, DROP_ON_DEATH);
            return ps.executeUpdate();
        }
    }
}
