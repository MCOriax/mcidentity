package io.github.mcoriax.mcidentity.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the human-readable duration formatter on {@link MCIdentityProvider}.
 */
class MCIdentityProviderFormatTimeTest extends ProviderTestSupport {

    @Test
    @DisplayName("Test time formatting")
    void testFormatTime() {
        assertEquals("0s", provider.formatTime(0));
        assertEquals("1s", provider.formatTime(1000));
        assertEquals("1m", provider.formatTime(60000));
        assertEquals("1m 1s", provider.formatTime(61000));
        assertEquals("59s", provider.formatTime(59000));
    }
}
