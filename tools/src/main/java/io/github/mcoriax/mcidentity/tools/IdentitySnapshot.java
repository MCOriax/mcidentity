package io.github.mcoriax.mcidentity.tools;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A read-only copy of a player's character, as plain data.
 *
 * @param statPoints The player's unspent stat points.
 * @param stats The player's stat values by stat name, in display order.
 * @param currentHealth The live health value.
 * @param currentEnergy The live energy value.
 * @param currentFood The live food value.
 */
public record IdentitySnapshot(
    int statPoints,
    Map<String, Integer> stats,
    double currentHealth,
    double currentEnergy,
    double currentFood
) {

    /**
     * Copies the stats so the snapshot cannot change after it is taken.
     */
    public IdentitySnapshot {
        stats = stats == null ? Map.of() : Collections.unmodifiableMap(new LinkedHashMap<>(stats));
    }
}
