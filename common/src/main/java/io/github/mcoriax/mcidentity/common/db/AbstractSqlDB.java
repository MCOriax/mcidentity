package io.github.mcoriax.mcidentity.common.db;

import com.zaxxer.hikari.HikariDataSource;
import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;
import io.github.mcoriax.mcidentity.api.model.ActionType;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;
import io.github.mcoriax.mcidentity.api.model.Profession;
import io.github.mcoriax.mcidentity.api.model.ProfessionProgress;
import io.github.mcoriax.mcidentity.common.model.ConfiguredProfession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

/**
 * Base class for JDBC-backed {@link IMCIdentityDB} implementations.
 *
 * <p>All query logic shared by the SQLite, MySQL, and PostgreSQL backends
 * lives here; concrete subclasses only supply their connection and the few
 * dialect-specific statements (schema DDL, insert-ignore, and upserts).
 * Every operation runs asynchronously on a dedicated daemon executor, so the
 * game thread is never blocked, and borrows a connection from a pool that
 * keeps one open per worker thread.</p>
 *
 * <p>A failed call is logged and fails its future.</p>
 */
public abstract class AbstractSqlDB implements IMCIdentityDB {

    /**
     * Logger for driver lookup, connection and statement failures.
     */
    private static final Logger LOGGER = Logger.getLogger(AbstractSqlDB.class.getName());

    private static final long CONNECT_TIMEOUT_MILLIS = 10_000L;

    /**
     * Runs every database operation off the game thread on this backend's own executor.
     */
    private final DatabaseWorker worker;

    /**
     * The open connections, one per worker thread. The first operation opens them.
     */
    final HikariDataSource connections = new HikariDataSource();

    /**
     * Creates the backend with its own asynchronous executor and connections.
     * @param poolSize The number of worker threads and connections. SQLite must use 1 so
     *                 file writes never contend; client-server databases may use more.
     * @param poolName The base name given to the worker threads.
     * @param driverClassName The JDBC driver.
     * @param jdbcUrl The JDBC URL.
     */
    protected AbstractSqlDB(int poolSize, String poolName, String driverClassName, String jdbcUrl) {
        this.worker = new DatabaseWorker(poolSize, poolName, LOGGER, SQLException.class);
        loadDriver(driverClassName);
        connections.setPoolName(poolName);
        connections.setJdbcUrl(jdbcUrl);
        connections.setMaximumPoolSize(poolSize);
        connections.setConnectionTimeout(CONNECT_TIMEOUT_MILLIS);
        // An unreachable database fails the operation, which logs it, and not the pool for good.
        connections.setInitializationFailTimeout(-1);
    }

    /**
     * Borrows a connection to the database.
     * @return The open connection; the caller closes it after the operation, which gives it back.
     * @throws SQLException If the connection cannot be established.
     */
    protected Connection openConnection() throws SQLException {
        return connections.getConnection();
    }

    /**
     * Registers a JDBC driver class, logging a warning when it is missing so
     * misconfigured servers get an actionable message instead of a later
     * "no suitable driver" failure.
     * @param driverClassName The fully qualified driver class name.
     */
    private static void loadDriver(String driverClassName) {
        try {
            Class.forName(driverClassName);
        } catch (ClassNotFoundException e) {
            LOGGER.warning("JDBC driver " + driverClassName + " is not on the classpath; database calls will fail until it is provided");
        }
    }

    // --- Dialect hooks ---

    /**
     * Supplies the ordered DDL statements creating the schema.
     * @return The dialect-specific schema statements.
     */
    protected abstract String[] schemaStatements();

    /**
     * Decides whether a schema statement failure may be ignored, e.g. a
     * "type already exists" error on re-run.
     * @param e The schema failure.
     * @return true when initialization should continue past the failure.
     */
    protected boolean isIgnorableSchemaError(SQLException e) {
        return false;
    }

    /**
     * Supplies this dialect's insert-if-absent statements.
     * @return The dialect's constant statements.
     */
    abstract InsertIgnoreStatements insertIgnoreStatements();

    /**
     * Supplies the upsert of the worn profession with (player_uuid,
     * active_profession) parameters.
     * @return The dialect-specific SQL.
     */
    protected abstract String upsertActiveProfessionSql();

    /**
     * Supplies the upsert of one profession's progress with (player_uuid,
     * profession_code, current_level, exp) parameters.
     * @return The dialect-specific SQL.
     */
    protected abstract String upsertProgressSql();

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> initializeSchema() {
        return writeOrThrow(conn -> SqlSchema.apply(conn, schemaStatements(), this::isIgnorableSchemaError),
            "Failed to initialize the database schema");
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> createProfession(String systemCode, String displayName) {
        String sql = insertIgnoreStatements().profession();
        return write(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, systemCode);
                ps.setString(2, displayName);
                ps.executeUpdate();
            }
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Collection<Profession>> getProfessions() {
        return worker.read(Collections.emptyList(), () -> withResult(conn -> {
            List<Profession> professions = new ArrayList<>();
            String sql = "SELECT system_code, display_name FROM identity_professions";
            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    professions.add(new ConfiguredProfession(rs.getString("system_code"), rs.getString("display_name")));
                }
            }
            return professions;
        }));
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> createPlayer(UUID playerUuid, PlayerStats stats) {
        String sql = insertIgnoreStatements().player();
        return writeOrThrow(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, playerUuid.toString());
                SqlPlayerRows.bindStats(ps, 2, stats);
                ps.executeUpdate();
            }
        }, "Failed to create the player's stats");
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Optional<ProfessionProgress>> getProgress(UUID playerUuid, String professionCode) {
        return read(conn -> {
            String sql = "SELECT current_level, exp FROM player_profession_progress WHERE player_uuid = ? AND profession_code = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, playerUuid.toString());
                ps.setString(2, professionCode);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.of(SqlPlayerRows.readProgress(rs));
                    }
                }
            }
            return Optional.empty();
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> updateProgress(UUID playerUuid, String professionCode, ProfessionProgress progress) {
        return write(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(upsertProgressSql())) {
                ps.setString(1, playerUuid.toString());
                ps.setString(2, professionCode);
                ps.setInt(3, progress.getLevel());
                ps.setInt(4, progress.getExp());
                ps.executeUpdate();
            }
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Boolean> replaceProgress(UUID playerUuid, String professionCode,
                                                      Optional<ProfessionProgress> expected, ProfessionProgress progress) {
        return read(conn -> {
            String sql = expected.isEmpty() ? insertIgnoreStatements().progress()
                : "UPDATE player_profession_progress SET current_level = ?, exp = ? "
                    + "WHERE player_uuid = ? AND profession_code = ? AND current_level = ? AND exp = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, progress.getLevel());
                ps.setInt(2, progress.getExp());
                ps.setString(3, playerUuid.toString());
                ps.setString(4, professionCode);
                if (expected.isPresent()) {
                    ps.setInt(5, expected.get().getLevel());
                    ps.setInt(6, expected.get().getExp());
                }
                return ps.executeUpdate() == 1;
            }
        });
    }

    @Override
    public CompletableFuture<Optional<PlayerStats>> getStats(UUID playerUuid) {
        return read(conn -> SqlPlayerRows.selectStats(conn, playerUuid));
    }

    @Override
    public CompletableFuture<Optional<PlayerStats>> changeStats(UUID playerUuid, Map<String, Integer> changes) {
        List<String> columns = List.copyOf(changes.keySet());
        String sql = StatStatements.change(columns);
        return read(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                for (int i = 0; i < columns.size(); i++) {
                    ps.setInt(i + 1, changes.get(columns.get(i)));
                    ps.setInt(i + 2 + columns.size(), changes.get(columns.get(i)));
                }
                ps.setString(columns.size() + 1, playerUuid.toString());
                return ps.executeUpdate() == 0 ? Optional.empty() : SqlPlayerRows.selectStats(conn, playerUuid);
            }
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Integer> getStat(UUID playerUuid, String statKey) {
        String sql = StatStatements.select(statKey);
        if (sql == null) {
            return CompletableFuture.completedFuture(0);
        }
        return read(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, playerUuid.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt(statKey);
                    }
                }
            }
            return 0;
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Optional<String>> getActiveProfession(UUID playerUuid) {
        return read(conn -> {
            String sql = "SELECT active_profession FROM player_professions WHERE player_uuid = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, playerUuid.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return Optional.ofNullable(rs.getString("active_profession"));
                    }
                }
            }
            return Optional.empty();
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> setActiveProfession(UUID playerUuid, String professionCode) {
        return write(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(upsertActiveProfessionSql())) {
                ps.setString(1, playerUuid.toString());
                ps.setString(2, professionCode);
                ps.executeUpdate();
            }
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> logAction(UUID playerUuid, String professionCode, ActionType actionType) {
        return write(conn -> {
            String sql = "INSERT INTO profession_logs (player_uuid, profession_code, action_type) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, playerUuid.toString());
                ps.setString(2, professionCode);
                ps.setString(3, actionType.name());
                ps.executeUpdate();
            }
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> updateStats(UUID playerUuid, PlayerStats stats) {
        return write(conn -> {
            String sql = "UPDATE player_stats SET stat_points = ?, energy = ?, health = ?, food = ?, strength = ?, defense = ?, wisdom = ?, luck = ?, agility = ?, resilience = ? WHERE player_uuid = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                SqlPlayerRows.bindStats(ps, 1, stats);
                ps.setString(11, playerUuid.toString());
                ps.executeUpdate();
            }
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> addStat(UUID playerUuid, String statKey, int amount) {
        String sql = StatStatements.add(statKey);
        if (sql == null) {
            return CompletableFuture.completedFuture(null);
        }
        return write(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, amount);
                ps.setString(2, playerUuid.toString());
                ps.executeUpdate();
            }
        });
    }

    /** {@inheritDoc} */
    @Override
    public void shutdown() {
        worker.shutdown();
        connections.close();
    }

    // --- Internal helpers: each borrows a connection for one unit of work ---

    private CompletableFuture<Void> write(SqlConsumer action) {
        return worker.write(() -> withConnection(action));
    }

    private CompletableFuture<Void> writeOrThrow(SqlConsumer action, String failureMessage) {
        return worker.writeOrThrow(() -> withConnection(action), failureMessage);
    }

    private <T> CompletableFuture<T> read(SqlFunction<T> action) {
        return worker.readOrThrow(() -> withResult(action));
    }

    private <T> T withResult(SqlFunction<T> action) throws SQLException {
        try (Connection conn = openConnection()) {
            return action.apply(conn);
        }
    }

    private void withConnection(SqlConsumer action) throws SQLException {
        try (Connection conn = openConnection()) {
            action.accept(conn);
        }
    }

    /** A write on an open connection. */
    @FunctionalInterface
    private interface SqlConsumer {
        void accept(Connection conn) throws SQLException;
    }

    /**
     * A read on an open connection.
     * @param <T> The result type.
     */
    @FunctionalInterface
    private interface SqlFunction<T> {
        T apply(Connection conn) throws SQLException;
    }
}
