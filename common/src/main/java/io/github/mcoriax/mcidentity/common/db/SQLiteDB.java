package io.github.mcoriax.mcidentity.common.db;

import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;

/**
 * SQLite implementation of {@link IMCIdentityDB}.
 *
 * <p>Stores everything in a single local database file, which makes it the
 * zero-configuration default backend. A single worker thread serializes all
 * access so file writes never contend, and foreign keys are enabled on its
 * connection. The schema matches the MCIdentity central server's SQLite
 * schema, so a database file can be moved between the two.</p>
 */
public class SQLiteDB extends AbstractSqlDB {

    /**
     * Creates a SQLite backend for the given database file.
     * @param dbPath The file path of the SQLite database.
     */
    public SQLiteDB(String dbPath) {
        super(1, "MCIdentity-SQLite", "org.sqlite.JDBC", "jdbc:sqlite:" + dbPath);
        connections.addDataSourceProperty("foreign_keys", "true");
    }

    /** {@inheritDoc} */
    @Override
    protected String[] schemaStatements() {
        return new String[] {
            "CREATE TABLE IF NOT EXISTS identity_keys (key_uuid VARCHAR(36) PRIMARY KEY, worn_by VARCHAR(36) UNIQUE, stat_points INT DEFAULT 0, energy INT DEFAULT 100, health INT DEFAULT 20, food INT DEFAULT 20, strength INT DEFAULT 0, defense INT DEFAULT 0, wisdom INT DEFAULT 0, luck INT DEFAULT 0, agility INT DEFAULT 0, resilience INT DEFAULT 0, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)",
            "CREATE TABLE IF NOT EXISTS identity_options (name VARCHAR(64) PRIMARY KEY, enabled BOOLEAN NOT NULL)"
        };
    }

    /** {@inheritDoc} */
}
