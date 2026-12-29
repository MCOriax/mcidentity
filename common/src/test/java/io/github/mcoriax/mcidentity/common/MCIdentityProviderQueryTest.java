package io.github.mcoriax.mcidentity.common;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Read-path delegation tests for {@link MCIdentityProvider}: the provider should
 * forward lookups to the database (lower-casing keys where documented) and pass
 * results straight through.
 */
class MCIdentityProviderQueryTest extends ProviderTestSupport {

    @Test
    @DisplayName("getStat lowercases the stat key")
    void testGetStatLowercased() {
        when(mockDatabase.getStat(eq(playerId), anyString())).thenReturn(CompletableFuture.completedFuture(42));
        assertEquals(42, provider.getStat(playerId, "Strength").join());
        verify(mockDatabase).getStat(playerId, "strength");
    }
}
