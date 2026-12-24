package io.github.mcoriax.mcidentity.common;

import io.github.mcoriax.mcidentity.api.effect.ProfessionEffect;
import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.api.model.ProfessionDefinition;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import io.github.mcoriax.mcidentity.common.model.ProfessionProgressRecord;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Which effects run, when they stop, and what happens when one fails.
 */
class ProfessionEffectsTest {

    private final UUID playerUuid = UUID.randomUUID();
    private final List<String> calls = new ArrayList<>();
    private final List<String> warnings = new ArrayList<>();
    private final ProfessionRegistry professions = new ProfessionRegistry();
    private final Logger logger = Logger.getAnonymousLogger();
    private final ProfessionEffects effects = new ProfessionEffects(professions, logger);

    @BeforeEach
    void setUp() {
        logger.setUseParentHandlers(false);
        logger.addHandler(new Handler() {
            @Override
            public void publish(LogRecord record) {
                warnings.add(record.getMessage());
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        });
        professions.register(ProfessionDefinition.builder("miner").effect("Broken").effect("glow").effect("missing").build());
        professions.register(ProfessionDefinition.builder("fighter").effect("rage").build());
    }

    private ProfessionEffect effect(String id, boolean broken) {
        return new ProfessionEffect() {
            @Override
            public String id() {
                return id;
            }

            @Override
            public void onWear(UUID uuid, int level) {
                record("wear " + level);
            }

            @Override
            public void onLevelChange(UUID uuid, int level) {
                record("level " + level);
            }

            @Override
            public void onRemove(UUID uuid) {
                record("remove");
            }

            private void record(String call) {
                if (broken) {
                    throw new IllegalStateException("broken");
                }
                calls.add(id + " " + call);
            }
        };
    }

    private void wear(String code, int level) {
        effects.start(new ActiveProfessionSession(playerUuid, code, new ProfessionProgressRecord(level, 0),
            PlayerStatsRecord.starting(), 20, 100, 20));
    }

    @Test
    void aSwapStopsTheOldEffectsAndStartsTheNew() {
        effects.register(effect("GLOW", false));
        effects.register(effect("rage", false));

        wear("miner", 3);
        effects.changeLevel(playerUuid, "miner", 4);
        wear("fighter", 1);
        effects.changeLevel(playerUuid, "miner", 5);
        effects.stop(playerUuid);
        effects.stop(playerUuid);

        assertEquals(List.of("GLOW wear 3", "GLOW level 4", "GLOW remove", "rage wear 1", "rage remove"), calls);
    }

    @Test
    void aBrokenEffectIsLoggedAndStopsNothing() {
        effects.register(effect("broken", true));
        effects.register(effect("glow", false));

        wear("miner", 1);
        effects.stopAll();

        assertEquals(List.of("glow wear 1", "glow remove"), calls);
        assertEquals(2, warnings.stream().filter(warning -> warning.equals("The profession effect broken failed")).count());
    }

    @Test
    void anUnknownEffectWarnsOnce() {
        effects.register(effect("broken", false));
        effects.register(effect("glow", false));

        wear("miner", 1);
        wear("miner", 1);

        assertEquals(List.of("A profession names the effect missing, but no plugin registered it."), warnings);
    }

    @Test
    void theFirstEffectWithAnIdWins() {
        assertTrue(effects.register(effect("glow", false)));
        assertFalse(effects.register(effect("GLOW", false)));
    }
}
