package io.github.mcoriax.mcidentity.bukkit;

import io.github.mcoriax.mcidentity.common.MCIdentityManager;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Proves a profession file is registered whole, and that a reserved code is left as it is.
 */
class ProfessionConfigLoaderTest {

    private final ProfessionConfigLoader loader = new ProfessionConfigLoader(Logger.getAnonymousLogger());

    @Test
    void registersAFileWithItsExpActions(@TempDir Path folder) throws IOException {
        Files.writeString(folder.resolve("loader_one.yml"), """
            system_code: Loader_One
            display_name: "One"
            level:
              max: 7
              exp_up: 130
            stats:
              luck: 15
            break_ore:
              coal_ore: 2
            dodge_action: 20
            """);

        loader.load(folder.toFile(), Set.of());

        assertEquals("One", MCIdentityManager.getProfessionDisplayName("loader_one"));
        assertEquals(Map.of("luck", 15), MCIdentityManager.getProfessionBaseStats("loader_one"));
        assertEquals(Map.of("break_ore", Map.of("coal_ore", 2), "dodge_action", "20"),
            MCIdentityManager.getProfessionExpConfig("loader_one"));
    }

    @Test
    void keepsAReservedProfession(@TempDir Path folder) throws IOException {
        MCIdentityManager.setProfessionDisplayName("loader_two", "Mine");
        Files.writeString(folder.resolve("loader_two.yml"), "display_name: \"Theirs\"\n");

        loader.load(folder.toFile(), Set.of("loader_two"));

        assertEquals("Mine", MCIdentityManager.getProfessionDisplayName("loader_two"));
    }

    @Test
    void aMissingFolderHoldsNoProfessions(@TempDir Path folder) {
        loader.load(folder.resolve("none").toFile(), Set.of());

        assertFalse(MCIdentityManager.getRegisteredProfessions().containsKey("none"));
    }
}
