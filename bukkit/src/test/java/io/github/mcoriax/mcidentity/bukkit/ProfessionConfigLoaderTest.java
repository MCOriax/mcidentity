package io.github.mcoriax.mcidentity.bukkit;

import io.github.mcoriax.mcidentity.api.model.ProfessionDefinition;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Proves a profession is registered whole, and that a code that exists is left as it is.
 */
class ProfessionConfigLoaderTest {

    private final MCIdentityProvider provider = new TestIdentity().provider;
    private final ProfessionConfigLoader loader = new ProfessionConfigLoader(provider, Logger.getAnonymousLogger());

    @Test
    void registersAProfessionWithItsExpActions() throws InvalidConfigurationException {
        load("loader_one", """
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

        ProfessionDefinition one = provider.getProfession("loader_one");
        assertEquals("One", one.displayName());
        assertEquals(7, one.maxLevel());
        assertEquals(130, one.expPerLevel());
        assertEquals(Map.of("luck", 15), one.baseStats());
        assertEquals(Map.of("break_ore", Map.of("coal_ore", "2"), "dodge_action", "20"), one.expActions());
        assertEquals(List.of("glow"), one.effects());
    }

    @Test
    void keepsAProfessionThatExists() throws InvalidConfigurationException {
        provider.registerProfession(ProfessionDefinition.builder("loader_two").displayName("Mine").build());
        load("loader_two", "display_name: Theirs");

        assertEquals("Mine", provider.getProfession("loader_two").displayName());
    }

    @Test
    void aProfessionThatCannotBeReadIsSkippedAndTheOthersLoad() {
        loader.load(Map.of("a", "text", "b", Map.of("level", Map.of("max", 0)), "c", Map.of()));

        assertFalse(provider.hasProfession("a"));
        assertFalse(provider.hasProfession("b"));
        assertEquals("C", provider.getProfession("c").displayName());
    }

    private void load(String key, String yaml) throws InvalidConfigurationException {
        YamlConfiguration content = new YamlConfiguration();
        content.loadFromString(yaml);
        loader.load(Map.of(key, content.getValues(false)));
    }
}
