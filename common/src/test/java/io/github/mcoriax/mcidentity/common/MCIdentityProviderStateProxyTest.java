package io.github.mcoriax.mcidentity.common;

import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import io.github.mcoriax.mcidentity.common.model.ProfessionProgressRecord;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Tests for {@link MCIdentityProvider}'s lifecycle helpers and the thin proxies
 * it exposes over the in-RAM state.
 */
class MCIdentityProviderStateProxyTest extends ProviderTestSupport {

    @Test
    @DisplayName("Shutdown closes storage")
    void testShutdown() {
        provider.shutdown();
        verify(mockDatabase).shutdown();
    }

    @Test
    @DisplayName("Test swap cooldown proxies delegate to the manager")
    void testSwapCooldownProxies() {
        provider.setSwapCooldownMinutes(1);
        provider.clearSwapCooldown(playerId);
        assertFalse(provider.isOnSwapCooldown(playerId));

        provider.setSwapCooldown(playerId);
        assertTrue(provider.isOnSwapCooldown(playerId));
        assertTrue(provider.getRemainingSwapCooldownMillis(playerId) > 0);

        provider.clearSwapCooldown(playerId);
        assertFalse(provider.isOnSwapCooldown(playerId));
    }

    @Test
    @DisplayName("Test pending-equip proxies delegate to the manager")
    void testEquipPendingProxies() {
        provider.setEquipPending(playerId, true);
        assertTrue(provider.isEquipPending(playerId));
        provider.setEquipPending(playerId, false);
        assertFalse(provider.isEquipPending(playerId));
    }

    @Test
    @DisplayName("Test formatTime proxy delegates to the manager")
    void testFormatTimeProxy() {
        assertEquals("1m", provider.formatTime(60000));
        assertEquals("0s", provider.formatTime(0));
    }

    @Test
    @DisplayName("Test getActiveProfession returns the cached session's profession code")
    void testGetActiveProfessionReturnsCachedProfession() {
        loadSession("warrior", new ProfessionProgressRecord(1, 0), PlayerStatsRecord.starting());

        assertEquals(Optional.of("warrior"), provider.getActiveProfession(playerId));
    }

    @Test
    @DisplayName("Test getActiveProfession is empty when no session is cached")
    void testGetActiveProfessionEmptyWithoutSession() {
        assertTrue(provider.getActiveProfession(playerId).isEmpty());
    }
}
