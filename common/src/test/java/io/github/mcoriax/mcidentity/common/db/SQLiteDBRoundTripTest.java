package io.github.mcoriax.mcidentity.common.db;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import java.util.Map;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * End-to-end tests running {@link SQLiteDB} against a real database file
 * through the SQLite JDBC driver, covering schema creation and every data
 * flow the plugin uses.
 */
class SQLiteDBRoundTripTest {

    @TempDir
    Path tempDir;

    private Path file;
    private SQLiteDB db;
    private UUID playerId;

    @BeforeEach
    void openDatabase() {
        file = tempDir.resolve("test.db");
        db = new SQLiteDB(file.toString());
        db.initializeSchema().join();
        playerId = UUID.randomUUID();
    }

    @AfterEach
    void closeDatabase() {
        db.shutdown();
    }

    private static PlayerStatsRecord stats(int statPoints) {
        return new PlayerStatsRecord(statPoints, 100, 20, 20, 7, 4, 1, 2, 3, 5);
    }

    @Test
    @DisplayName("Schema initialization can run twice")
    void schemaIsIdempotent() {
        assertDoesNotThrow(() -> db.initializeSchema().join());
    }

    @Test
    @DisplayName("createPlayer stores the starting stats once and never overwrites them")
    void createPlayerIsInsertOnly() {
        db.createPlayer(playerId, stats(0)).join();
        db.createPlayer(playerId, stats(99)).join();

        PlayerStats stored = db.getStats(playerId).join().orElseThrow();
        assertEquals(0, stored.getStatPoints());
        assertEquals(7, stored.getStrength());
        assertEquals(5, stored.getResilience());
    }

    @Test
    @DisplayName("Stats update as a whole and one stat at a time")
    void statsUpdate() {
        db.createPlayer(playerId, stats(0)).join();

        db.updateStats(playerId, stats(12)).join();
        assertEquals(12, db.getStats(playerId).join().orElseThrow().getStatPoints());

        db.addStat(playerId, "strength", 3).join();
        assertEquals(10, db.getStat(playerId, "strength").join());
        assertEquals(0, db.getStat(playerId, "not_a_stat").join());
    }

    @Test
    @DisplayName("Several stats change together or not at all")
    void changeStats() {
        assertTrue(db.changeStats(playerId, Map.of("stat_points", 1)).join().isEmpty());
        db.createPlayer(playerId, stats(10)).join();

        PlayerStats spent = db.changeStats(playerId, Map.of("stat_points", -4, "strength", 4)).join().orElseThrow();
        assertEquals(6, spent.getStatPoints());
        assertEquals(11, spent.getStrength());

        assertTrue(db.changeStats(playerId, Map.of("stat_points", -7, "strength", 7)).join().isEmpty());
        assertEquals(11, db.getStats(playerId).join().orElseThrow().getStrength());
        assertThrows(IllegalArgumentException.class, () -> db.changeStats(playerId, Map.of("x = 1; --", 1)));
    }

    @Test
    @DisplayName("A read that fails does not look like an empty answer")
    void failedReadFails() throws Exception {
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:" + file)) {
            conn.createStatement().execute("DROP TABLE player_stats");
        }
        assertThrows(java.util.concurrent.CompletionException.class, () -> db.getStats(playerId).join());
    }

}
