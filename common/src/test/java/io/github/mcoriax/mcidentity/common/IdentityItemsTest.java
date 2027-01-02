package io.github.mcoriax.mcidentity.common;

import io.github.mcengine.mclibs.api.account.Account;
import io.github.mcengine.mclibs.api.account.AccountInventories;
import io.github.mcoriax.mcidentity.api.model.IdentityStorage;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

/**
 * Each storage of an identity opens only when it is switched on, under an account of the identity and not of the player.
 */
class IdentityItemsTest {

    private final UUID player = UUID.randomUUID();
    private final IdentityServer server = mock(IdentityServer.class);
    private final AccountInventories inventories = mock(AccountInventories.class);
    private final IdentityItems items = new IdentityItems(server);

    @Test
    void opensOnlyWhatIsSwitchedOn() {
        Account identity = new Account("identity", player);
        when(server.accountInventories()).thenReturn(Optional.of(inventories));
        when(server.isStorageEnabled(IdentityStorage.INVENTORY)).thenReturn(true);
        when(inventories.openInventory(player, identity, 2)).thenReturn(CompletableFuture.completedFuture(true));

        assertTrue(items.open(player, IdentityStorage.INVENTORY, 2).join());
        assertThrows(CompletionException.class, () -> items.open(player, IdentityStorage.ENDERCHEST, 1).join());

        verify(inventories).openInventory(player, identity, 2);
        verifyNoMoreInteractions(inventories);
    }

    @Test
    void needsAPluginThatKeepsTheItems() {
        when(server.isStorageEnabled(IdentityStorage.ENDERCHEST)).thenReturn(true);
        when(server.accountInventories()).thenReturn(Optional.empty());

        CompletionException refused =
            assertThrows(CompletionException.class, () -> items.open(player, IdentityStorage.ENDERCHEST, 1).join());
        assertEquals("Plugin MCRealm or MCMultiverse isn't installed.", refused.getCause().getMessage());
    }
}
