package io.github.mcoriax.mcidentity.common;

import io.github.mcoriax.mcidentity.api.model.ProfessionDefinition;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The professions of this server, by code. It always holds the base profession,
 * and the first registration of a code wins.
 *
 * <p>Internal: {@link MCIdentityProvider} owns the one instance and is the way in.</p>
 */
final class ProfessionRegistry {

    private static final ProfessionDefinition BASE = ProfessionDefinition.builder(BaseProfession.CODE)
        .displayName(BaseProfession.DISPLAY_NAME)
        .levels(BaseProfession.MAX_LEVEL, BaseProfession.EXP_PER_LEVEL)
        .build();

    private final Map<String, ProfessionDefinition> professions = new ConcurrentHashMap<>(Map.of(BASE.code(), BASE));

    /**
     * Registers a profession whose code is still free.
     * @param profession The profession.
     * @return false when the code is taken, and nothing changed.
     */
    boolean register(ProfessionDefinition profession) {
        return professions.putIfAbsent(profession.code(), profession) == null;
    }

    /**
     * Reports whether a profession exists.
     * @param code The code.
     * @return true when it is registered.
     */
    boolean contains(String code) {
        return professions.containsKey(ProfessionDefinition.normalize(code));
    }

    /**
     * Reads a profession. A player can still wear one whose file is gone, so an
     * unknown code gives a definition with the defaults.
     * @param code The code.
     * @return The profession.
     */
    ProfessionDefinition get(String code) {
        ProfessionDefinition profession = professions.get(ProfessionDefinition.normalize(code));
        return profession != null ? profession : ProfessionDefinition.builder(code).build();
    }

    /**
     * Lists every profession.
     * @return The base profession, then the others by code.
     */
    List<ProfessionDefinition> all() {
        return professions.values().stream()
            .sorted(Comparator.<ProfessionDefinition, Boolean>comparing(profession -> profession != BASE)
                .thenComparing(ProfessionDefinition::code))
            .toList();
    }
}
