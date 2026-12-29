package io.github.mcoriax.mcidentity.common;

import io.github.mcoriax.mcidentity.api.display.IdentityDisplay;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;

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
    @DisplayName("A display is registered once and can be taken back")
    void testDisplays() {
        IdentityDisplay display = new IdentityDisplay() { };

        assertTrue(provider.registerDisplay(display));
        assertFalse(provider.registerDisplay(display));
        assertEquals(List.of(display), provider.getDisplays());
        assertTrue(provider.unregisterDisplay(display));
        assertTrue(provider.getDisplays().isEmpty());
    }

    @Test
    @DisplayName("refreshDisplay asks the server to draw again")
    void testRefreshDisplay() {
        provider.refreshDisplay(playerId);
        verify(server).displayChanged(playerId);
    }
}
