package io.github.mcoriax.mcidentity.bukkit;

import io.github.mcoriax.mcidentity.api.model.ProfessionDefinition;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Proves a profession file is registered whole, and that a code that exists is left as it is.
 */
class ProfessionConfigLoaderTest {

    private final MCIdentityProvider provider = new TestIdentity().provider;
    private final ProfessionConfigLoader loader = new ProfessionConfigLoader(provider, Logger.getAnonymousLogger());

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
            effects: [Glow]
            """);

        loader.load(folder.toFile());

        ProfessionDefinition one = provider.getProfession("loader_one");
        assertEquals("One", one.displayName());
        assertEquals(7, one.maxLevel());
        assertEquals(130, one.expPerLevel());
        assertEquals(Map.of("luck", 15), one.baseStats());
        assertEquals(Map.of("break_ore", Map.of("coal_ore", "2"), "dodge_action", "20"), one.expActions());
        assertEquals(List.of("glow"), one.effects());
    }

    @Test
    void keepsAProfessionThatExists(@TempDir Path folder) throws IOException {
        provider.registerProfession(ProfessionDefinition.builder("loader_two").displayName("Mine").build());
        Files.writeString(folder.resolve("loader_two.yml"), "display_name: \"Theirs\"\n");

        loader.load(folder.toFile());

        assertEquals("Mine", provider.getProfession("loader_two").displayName());
    }

    @Test
    void aFileThatCannotBeReadIsSkippedAndTheOthersLoad(@TempDir Path folder) throws IOException {
        Files.writeString(folder.resolve("a.yml"), "display_name: \"open\n  x: [");
        Files.writeString(folder.resolve("b.yml"), "level:\n  max: 0\n");
        Files.writeString(folder.resolve("c.yml"), "");

        loader.load(folder.toFile());

        assertFalse(provider.hasProfession("a"));
        assertFalse(provider.hasProfession("b"));
        assertEquals("C", provider.getProfession("c").displayName());
    }

    @Test
    void aMissingFolderHoldsNoProfessions(@TempDir Path folder) {
        loader.load(folder.resolve("none").toFile());

        assertEquals(1, provider.getProfessions().size());
    }
}
