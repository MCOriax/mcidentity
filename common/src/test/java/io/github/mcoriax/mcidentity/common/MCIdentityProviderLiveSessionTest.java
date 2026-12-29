package io.github.mcoriax.mcidentity.common;

import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for caching and mutating the in-RAM {@link io.github.mcoriax.mcidentity.api.model.IdentitySession} store.
 */
class MCIdentityProviderLiveSessionTest extends ProviderTestSupport {

    private static PlayerStatsRecord stats(int statPoints) {
        return new PlayerStatsRecord(statPoints, 100, 20, 20, 0, 0, 0, 0, 0, 0);
    }

    @Test
    @DisplayName("A cached session is read back by player UUID and removed on quit")
    void testSessionCaching() {
        loadSession(stats(5));
        assertTrue(provider.getSession(playerId).isPresent());

        provider.removeSession(playerId);
        assertFalse(provider.getSession(playerId).isPresent());
    }

    @Test
    @DisplayName("Current values and stats update in place")
    void testSessionUpdates() {
        loadSession(stats(5));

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
}
