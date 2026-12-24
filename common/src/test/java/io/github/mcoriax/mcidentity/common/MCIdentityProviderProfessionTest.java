package io.github.mcoriax.mcidentity.common;

import io.github.mcoriax.mcidentity.api.model.ProfessionDefinition;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.when;

/**
 * Tests for {@link ProfessionDefinition} and for registering one.
 */
class MCIdentityProviderProfessionTest extends ProviderTestSupport {

    @Test
    @DisplayName("Everything a definition holds is read back, whatever the case of the code")
    void readsBackWhatWasRegistered() {
        Map<String, String> byTarget = new LinkedHashMap<>();
        byTarget.put("ZOMBIE", "20");
        byTarget.put("cow", "3~7");
        ProfessionDefinition rogue = ProfessionDefinition.builder(" Rogue ").displayName("The Rogue").levels(50, 5000)
            .baseStat("strength", 7).statsRandom("5").skin("skin").expAction("Dodge_Action", "20")
            .expAction("kill_mob", byTarget).effect("Shadow").effect("shadow").build();
        byTarget.clear();

        assertTrue(provider.registerProfession(rogue));

        assertTrue(provider.hasProfession("ROGUE"));
        ProfessionDefinition read = provider.getProfession("ROGUE");
        assertEquals("rogue", read.code());
        assertEquals("The Rogue", read.displayName());
        assertEquals(50, read.maxLevel());
        assertEquals(5000, read.expPerLevel());
        assertEquals(Map.of("strength", 7), read.baseStats());
        assertEquals("5", read.statsRandom());
        assertEquals(List.of("skin"), read.skins());
        assertEquals(Map.of("dodge_action", "20", "kill_mob", Map.of("zombie", "20", "cow", "3~7")), read.expActions());
        assertEquals(List.of("shadow"), read.effects());
    }

    @Test
    @DisplayName("An unknown profession has the defaults and is not registered")
    void unknownProfessionHasDefaults() {
        ProfessionDefinition unknown = provider.getProfession("old_mage");

        assertFalse(provider.hasProfession("old_mage"));
        assertEquals("Old_mage", unknown.displayName());
        assertEquals(100, unknown.maxLevel());
        assertEquals(10_000, unknown.expPerLevel());
        assertEquals("0", unknown.statsRandom());
        assertTrue(unknown.expActions().isEmpty());
    }

    @Test
    @DisplayName("The first registration of a code wins, and the base profession is always there first")
    void theFirstRegistrationWins() {
        assertTrue(provider.registerProfession(ProfessionDefinition.builder("miner").displayName("Mine").build()));
        assertFalse(provider.registerProfession(ProfessionDefinition.builder("MINER").displayName("Theirs").build()));
        assertFalse(provider.registerProfession(ProfessionDefinition.builder(BaseProfession.CODE).build()));
        assertTrue(provider.registerProfession(ProfessionDefinition.builder("archer").build()));

        assertEquals(List.of("Player", "Archer", "Mine"),
            provider.getProfessions().stream().map(ProfessionDefinition::displayName).toList());
        assertEquals(BaseProfession.MAX_LEVEL, provider.getProfession(BaseProfession.CODE).maxLevel());
    }

    @Test
    @DisplayName("A definition that cannot work is refused")
    void refusesInvalidDefinitions() {
        assertThrows(IllegalArgumentException.class, () -> ProfessionDefinition.builder(" "));
        assertThrows(IllegalArgumentException.class, () -> ProfessionDefinition.builder("a").displayName("").build());
        assertThrows(IllegalArgumentException.class, () -> ProfessionDefinition.builder("a").levels(0, 1).build());
        assertThrows(IllegalArgumentException.class, () -> ProfessionDefinition.builder("a").levels(1, -1).build());
        assertThrows(IllegalArgumentException.class, () -> ProfessionDefinition.builder("a").effect("").build());
    }

    @Test
    @DisplayName("Storage gets its schema first, then every profession")
    void initializesStorage() {
        when(mockDatabase.initializeSchema()).thenReturn(CompletableFuture.completedFuture(null));
        when(mockDatabase.createProfession(anyString(), any())).thenReturn(CompletableFuture.completedFuture(null));
        provider.registerProfession(ProfessionDefinition.builder("miner").build());

        provider.initializeStorage().join();

        var order = inOrder(mockDatabase);
        order.verify(mockDatabase).initializeSchema();
        order.verify(mockDatabase).createProfession("player", "Player");
        order.verify(mockDatabase).createProfession("miner", "Miner");
    }
}
