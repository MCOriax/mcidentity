package io.github.mcoriax.mcidentity.common;

import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import io.github.mcoriax.mcidentity.common.model.ProfessionProgressRecord;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

/**
 * Tests for caching and mutating the in-RAM {@link ActiveProfessionSession} store.
 */
class MCIdentityProviderLiveSessionTest extends ProviderTestSupport {

    private static PlayerStatsRecord stats(int statPoints) {
        return new PlayerStatsRecord(statPoints, 100, 20, 20, 0, 0, 0, 0, 0, 0);
    }

    @Test
    @DisplayName("A cached session is read back by player UUID and removed on quit")
    void testSessionCaching() {
        loadSession("miner", new ProfessionProgressRecord(3, 40), stats(5));

        Optional<ActiveProfessionSession> cached = provider.getSession(playerId);
        assertTrue(cached.isPresent());
        assertEquals("miner", cached.get().professionCode());
        assertEquals(Optional.of("miner"), provider.getActiveProfession(playerId));

        provider.removeSession(playerId);
        assertFalse(provider.getSession(playerId).isPresent());
        assertTrue(provider.getActiveProfession(playerId).isEmpty());
    }

    @Test
    @DisplayName("Current values and stats update in place")
    void testSessionUpdates() {
        loadSession("miner", new ProfessionProgressRecord(3, 40), stats(5));

        provider.updateHealth(playerId, 80.0);
        assertEquals(80.0, provider.getSession(playerId).get().currentHealth());

        provider.updateEnergy(playerId, 30.0);
        assertEquals(30.0, provider.getSession(playerId).get().currentEnergy());

        provider.updateFood(playerId, 15.0);
        assertEquals(15.0, provider.getSession(playerId).get().currentFood());

        provider.restoreCurrentValues(playerId);
        assertEquals(20.0, provider.getSession(playerId).get().currentHealth());
        assertEquals(100.0, provider.getSession(playerId).get().currentEnergy());
        assertEquals(20.0, provider.getSession(playerId).get().currentFood());

        PlayerStatsRecord newStats = stats(9);
        provider.updateStats(playerId, newStats);
        assertEquals(newStats, provider.getSession(playerId).get().stats());
    }

    @Test
    @DisplayName("Progress updates only apply to the profession that is worn")
    void testProgressOnlyForWornProfession() {
        loadSession("miner", new ProfessionProgressRecord(3, 40), stats(5));

        provider.updateProgress(playerId, "fighter", new ProfessionProgressRecord(9, 0));
        assertEquals(3, provider.getSession(playerId).get().progress().getLevel());

        provider.updateProgress(playerId, "miner", new ProfessionProgressRecord(4, 1));
        assertEquals(4, provider.getSession(playerId).get().progress().getLevel());
    }

    @Test
    @DisplayName("Changing profession swaps the code and progress and keeps the stats")
    void testUpdateProfession() {
        loadSession("miner", new ProfessionProgressRecord(3, 40), stats(5));

        when(mockDatabase.setActiveProfession(playerId, "fighter")).thenReturn(CompletableFuture.completedFuture(null));
        when(mockDatabase.getProgress(playerId, "fighter"))
            .thenReturn(CompletableFuture.completedFuture(Optional.of(new ProfessionProgressRecord(7, 2))));
        provider.setActiveProfession(playerId, "fighter").join();

        ActiveProfessionSession updated = provider.getSession(playerId).get();
        assertEquals("fighter", updated.professionCode());
        assertEquals(7, updated.progress().getLevel());
        assertEquals(5, updated.stats().getStatPoints());
    }
}
