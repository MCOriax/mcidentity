package io.github.mcoriax.mcidentity.bukkit.commands;

import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.bukkit.tabcompleter.MCIdentityTabCompleter;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** Without MCMultiverse and MCRealm nothing offers the items of an identity, and typing it anyway says why. */
class StorageWithoutPluginTest {

    private final CommandSender console = mock(CommandSender.class);
    private final MCIdentityLifecycle lifecycle = mock(MCIdentityLifecycle.class);

    @Test
    void everyFormSaysWhichPluginIsMissing() {
        when(lifecycle.provider()).thenReturn(mock(MCIdentityProvider.class));
        when(console.hasPermission(anyString())).thenReturn(true);
        MCIdentityCommand command = new MCIdentityCommand(lifecycle);

        for (String[] args : List.of(new String[]{"inventory"}, new String[]{"enderchest", "set", "true"})) {
            command.onCommand(console, mock(Command.class), "identity", args);
        }

        verify(console, times(2)).sendMessage(ChatColor.RED + "Plugin MCRealm or MCMultiverse isn't installed.");
    }

    @Test
    void completionOffersNeitherStorage() {
        when(console.hasPermission(anyString())).thenReturn(true);
        MCIdentityTabCompleter completer = new MCIdentityTabCompleter(() -> false);

        assertEquals(List.of("help", "check", "stats", "unwear", "key", "drop_on_death"), completer.onTabComplete(console, mock(Command.class), "identity", new String[]{""}));
        assertEquals(List.of(), completer.onTabComplete(console, mock(Command.class), "identity", new String[]{"inventory", ""}));
    }
}
