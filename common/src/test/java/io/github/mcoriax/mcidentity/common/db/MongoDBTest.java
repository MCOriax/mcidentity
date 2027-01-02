package io.github.mcoriax.mcidentity.common.db;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import java.util.Map;
import com.mongodb.client.result.UpdateResult;
import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import org.bson.Document;
import org.bson.conversions.Bson;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Delegation tests for the MongoDB backend over a mocked database handle.
 */
class MongoDBTest {

    /**
     * Backend wired to the mocked database handle.
     */
    static class TestMongoDB extends MongoDB {
        TestMongoDB(MongoDatabase database) {
            super(database);
        }
    }

    private MongoDatabase mockDatabase;
    private MongoCollection<Document> mockCollection;
    private FindIterable<Document> mockFind;
    private UUID playerId;
    private TestMongoDB db;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setUpFixtures() {
        mockDatabase = mock(MongoDatabase.class);
        mockCollection = mock(MongoCollection.class);
        mockFind = mock(FindIterable.class);
        playerId = UUID.randomUUID();
        db = new TestMongoDB(mockDatabase);

        when(mockDatabase.getCollection(anyString())).thenReturn(mockCollection);
        when(mockCollection.find(any(Bson.class))).thenReturn(mockFind);
    }

    @AfterEach
    void shutdown() {
        db.shutdown();
    }

    @Test
    @DisplayName("A new key is a document keyed by its UUID that nobody wears")
    void createKeyInserts() {
        UUID key = UUID.randomUUID();
        db.createKey(key, new PlayerStatsRecord(0, 100, 20, 20, 1, 2, 3, 4, 5, 6)).join();

        verify(mockDatabase).getCollection("identity_keys");
        ArgumentCaptor<Document> inserted = ArgumentCaptor.forClass(Document.class);
        verify(mockCollection).insertOne(inserted.capture());
        assertEquals(key.toString(), inserted.getValue().getString("_id"));
        assertFalse(inserted.getValue().containsKey("worn_by"));
    }

    @Test
    @DisplayName("Stats read from the player's document")
    void statsRead() {
        Document stats = new Document("stat_points", 7).append("energy", 90).append("health", 25).append("strength", 8);
        when(mockFind.first()).thenReturn(stats);

        PlayerStats read = db.getStats(playerId).join().orElseThrow();
        assertEquals(7, read.getStatPoints());
        assertEquals(90, read.getEnergy());
        assertEquals(8, read.getStrength());
    }

    @Test
    @DisplayName("A stat change that finds no fitting document is refused")
    void changeStatsRefused() {
        assertTrue(db.changeStats(playerId, Map.of("stat_points", -5, "luck", 5)).join().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> db.changeStats(playerId, Map.of("$where", 1)));
    }

    @Test
    @DisplayName("Stat keys outside the allow-list never reach MongoDB")
    void statAllowList() {
        db.addStat(playerId, "$where", 1).join();
        assertEquals(0, db.getStat(playerId, "1=1").join());
        verify(mockDatabase, never()).getCollection(anyString());
    }
}
