package io.github.mcoriax.mcidentity.common;

import io.github.mcoriax.mcidentity.api.effect.ProfessionEffect;
import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.api.model.ProfessionDefinition;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Starts and stops the effects of the profession each player wears.
 *
 * <p>Internal: {@link MCIdentityProvider} owns the one instance and is the way
 * in. The caller runs every call on the player's thread.</p>
 */
final class ProfessionEffects {

    /** The effects running for one player, and the profession they belong to. */
    private record Running(String professionCode, List<ProfessionEffect> effects) {}

    private final ProfessionRegistry professions;
    private final Logger logger;
    private final Map<String, ProfessionEffect> registered = new ConcurrentHashMap<>();
    private final Map<UUID, Running> running = new ConcurrentHashMap<>();
    private final Set<String> reportedUnknown = ConcurrentHashMap.newKeySet();

    ProfessionEffects(ProfessionRegistry professions, Logger logger) {
        this.professions = professions;
        this.logger = logger;
    }

    /**
     * Registers an effect whose id is still free.
     * @param effect The effect.
     * @return false when the id is taken, and nothing changed.
     */
    boolean register(ProfessionEffect effect) {
        return registered.putIfAbsent(ProfessionDefinition.normalize(effect.id()), effect) == null;
    }

    /**
     * Stops what runs for a player and starts the effects of the worn profession.
     * @param session The player's session.
     */
    void start(ActiveProfessionSession session) {
        UUID playerUuid = session.playerUuid();
        stop(playerUuid);
        List<ProfessionEffect> effects = professions.get(session.professionCode()).effects().stream()
            .map(this::find).filter(Objects::nonNull).toList();
        if (effects.isEmpty()) {
            return;
        }
        running.put(playerUuid, new Running(session.professionCode(), effects));
        int level = session.progress().getLevel();
        effects.forEach(effect -> call(effect, e -> e.onWear(playerUuid, level)));
    }

    /**
     * Tells the running effects about a new level, unless the player changed profession since.
     * @param playerUuid The player's UUID.
     * @param professionCode The profession that levelled up.
     * @param level The new level.
     */
    void changeLevel(UUID playerUuid, String professionCode, int level) {
        Running current = running.get(playerUuid);
        if (current != null && current.professionCode().equals(professionCode)) {
            current.effects().forEach(effect -> call(effect, e -> e.onLevelChange(playerUuid, level)));
        }
    }

    /**
     * Stops what runs for a player.
     * @param playerUuid The player's UUID.
     */
    void stop(UUID playerUuid) {
        Running current = running.remove(playerUuid);
        if (current != null) {
            current.effects().forEach(effect -> call(effect, e -> e.onRemove(playerUuid)));
        }
    }

    /** Stops what runs for every player. */
    void stopAll() {
        List.copyOf(running.keySet()).forEach(this::stop);
    }

    private ProfessionEffect find(String id) {
        ProfessionEffect effect = registered.get(id);
        if (effect == null && reportedUnknown.add(id)) {
            logger.warning("A profession names the effect " + id + ", but no plugin registered it.");
        }
        return effect;
    }

    /** An effect is code of another plugin: whatever it throws stays here, also when its classes are gone. */
    private void call(ProfessionEffect effect, Consumer<ProfessionEffect> action) {
        try {
            action.accept(effect);
        } catch (RuntimeException | LinkageError e) {
            logger.log(Level.WARNING, "The profession effect " + effect.id() + " failed", e);
        }
    }
}
