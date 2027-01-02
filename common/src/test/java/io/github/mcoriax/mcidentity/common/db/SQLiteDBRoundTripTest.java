package io.github.mcoriax.mcidentity.common.db;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import java.util.Map;
import io.github.mcoriax.mcidentity.api.model.KeyCause;
import java.util.Optional;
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
import static org.junit.jupiter.api.Assertions.assertFalse;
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

    /** Makes a key and puts it on the player. */
    private UUID wornKey(PlayerStatsRecord stats) {
        UUID key = UUID.randomUUID();
        db.createKey(key, stats).join();
        assertTrue(db.wearKey(playerId, key).join());
        return key;
    }

    @Test
    @DisplayName("A key is worn by one player, a player wears one key, and the stats stay with the key")
    void wearAndUnwear() {
        UUID key = wornKey(stats(3));
        assertEquals(Optional.of(key), db.getWornKey(playerId).join());

        UUID other = UUID.randomUUID();
        assertFalse(db.wearKey(other, key).join());
        UUID second = UUID.randomUUID();
        db.createKey(second, stats(9)).join();
        assertThrows(java.util.concurrent.CompletionException.class, () -> db.wearKey(playerId, second).join());
        assertFalse(db.wearKey(other, UUID.randomUUID()).join());

        assertEquals(Optional.of(key), db.unwearKey(playerId, KeyCause.COMMAND).join());
        assertTrue(db.getStats(playerId).join().isEmpty());
        assertTrue(db.unwearKey(playerId, KeyCause.COMMAND).join().isEmpty());

        assertTrue(db.wearKey(other, key).join());
        assertEquals(3, db.getStats(other).join().orElseThrow().getStatPoints());
    }

    @Test
    @DisplayName("drop_on_death is off until it is turned on, and can be turned off again")
    void dropOnDeath() {
        assertFalse(db.getDropOnDeath().join());
        db.setDropOnDeath(true).join();
        assertTrue(db.getDropOnDeath().join());
        db.setDropOnDeath(false).join();
        assertFalse(db.getDropOnDeath().join());
    }

    @Test
    @DisplayName("Stats update as a whole and one stat at a time")
    void statsUpdate() {
        wornKey(stats(0));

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
        wornKey(stats(10));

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
            conn.createStatement().execute("DROP TABLE identity_keys");
        }
        assertThrows(java.util.concurrent.CompletionException.class, () -> db.getStats(playerId).join());
    }

}
