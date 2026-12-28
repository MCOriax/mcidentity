package io.github.mcoriax.mcidentity.common;

import io.github.mcoriax.mcidentity.api.model.ProfessionProgress;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.LongSupplier;

/**
 * Lets one entry about EXP pass each minute for a player and a profession, because a miner earns EXP
 * several times a second. No EXP goes missing: an entry starts where the one before it ended.
 */
final class ExpEntries {

    private static final long MINUTE = 60_000L;
    private static final int MAX_KEPT = 10_000;

    private record Key(UUID player, String profession) {
    }

    private record Written(long at, ProfessionProgress progress) {
    }

    private final LongSupplier clock;
    private final Map<Key, Written> last = new HashMap<>();

    ExpEntries(LongSupplier clock) {
        this.clock = clock;
    }

    /**
     * Says where an entry about this change starts: at the end of the last entry, or at the change itself
     * when there is none. It is empty when the last entry is younger than a minute.
     */
    synchronized Optional<ProfessionProgress> start(UUID player, String profession, ProfessionProgress before,
                                                    ProfessionProgress after) {
        long now = clock.getAsLong();
        Key key = new Key(player, profession);
        Written earlier = last.get(key);
        if (earlier != null && now - earlier.at() < MINUTE) {
            return Optional.empty();
        }
        if (last.size() >= MAX_KEPT) {
            last.clear();
        }
        last.put(key, new Written(now, after));
        return Optional.of(earlier == null ? before : earlier.progress());
    }
}
