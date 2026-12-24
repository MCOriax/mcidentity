package io.github.mcoriax.mcidentity.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the transient per-player state tracked by {@link MCIdentityProvider}:
 * swap cooldowns and pending-equip flags.
 */
class MCIdentityProviderPlayerStateTest extends ProviderTestSupport {

    @Test
    @DisplayName("Test swap cooldown logic")
    void testSwapCooldown() throws InterruptedException {
        provider.setSwapCooldownMinutes(1);
        assertFalse(provider.isOnSwapCooldown(playerId));

        provider.setSwapCooldown(playerId);
        assertTrue(provider.isOnSwapCooldown(playerId));

        long remaining = provider.getRemainingSwapCooldownMillis(playerId);
        assertTrue(remaining > 0 && remaining <= 60000);

        provider.clearSwapCooldown(playerId);
        assertFalse(provider.isOnSwapCooldown(playerId));
        assertEquals(0, provider.getRemainingSwapCooldownMillis(playerId));
    }

    @Test
    @DisplayName("Test pending equipment state")
    void testPendingEquip() {
        assertFalse(provider.isEquipPending(playerId));
        provider.setEquipPending(playerId, true);
        assertTrue(provider.isEquipPending(playerId));
        provider.setEquipPending(playerId, false);
        assertFalse(provider.isEquipPending(playerId));
    }
}
