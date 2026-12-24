package io.github.mcoriax.mcidentity.api.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Everything one profession is made of. A profession file and a plugin that
 * registers a profession in code both end up as this.
 *
 * @param code The unique system code, in lower case.
 * @param displayName The name players see.
 * @param maxLevel The highest level, at least 1.
 * @param expPerLevel The EXP one level costs; 0 means that it never levels up.
 * @param baseStats The stats by name. MCIdentity stores them for other plugins and does not add them to a player.
 * @param statsRandom The stat roll, such as {@code 100~120}. MCIdentity stores it for other plugins and does not roll it.
 * @param skins The Base64 head textures; menus show the first one.
 * @param expActions The rewards by action key. A value is a {@code String} reward, or a
 *                   {@code Map<String, String>} of rewards by target or amount range, in the order given.
 * @param effects The ids of the effects that run while the profession is worn.
 */
public record ProfessionDefinition(
    String code,
    String displayName,
    int maxLevel,
    int expPerLevel,
    Map<String, Integer> baseStats,
    String statsRandom,
    List<String> skins,
    Map<String, Object> expActions,
    List<String> effects
) {

    /**
     * Checks the values and copies the collections, so the definition cannot change.
     * @throws IllegalArgumentException When the code or name is blank, the maximum level is below 1
     *                                  or the EXP per level is below 0.
     */
    public ProfessionDefinition {
        code = normalize(code);
        if (displayName == null || displayName.isBlank()) {
            throw new IllegalArgumentException("the display name of " + code + " is blank");
        }
        if (maxLevel < 1) {
            throw new IllegalArgumentException("the maximum level of " + code + " is below 1: " + maxLevel);
        }
        if (expPerLevel < 0) {
            throw new IllegalArgumentException("the EXP per level of " + code + " is below 0: " + expPerLevel);
        }
        baseStats = Collections.unmodifiableMap(new LinkedHashMap<>(baseStats));
        skins = List.copyOf(skins);
        expActions = copyActions(expActions);
        effects = effects.stream().map(ProfessionDefinition::normalize).distinct().toList();
    }

    /**
     * Folds a profession code or effect id to the form it is stored in.
     * @param code The code as given.
     * @return The code without outer spaces, in lower case.
     * @throws IllegalArgumentException When the code is null or blank.
     */
    public static String normalize(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("the code is blank");
        }
        return code.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Starts a definition with the defaults of a profession file: the
     * capitalized code as name, 100 levels of 10000 EXP, and nothing else.
     * @param code The system code.
     * @return The builder.
     * @throws IllegalArgumentException When the code is null or blank.
     */
    public static Builder builder(String code) {
        return new Builder(normalize(code));
    }

    private static Map<String, Object> copyActions(Map<String, Object> actions) {
        Map<String, Object> copy = new LinkedHashMap<>();
        actions.forEach((action, reward) -> copy.put(normalize(action),
            reward instanceof Map<?, ?> rewards ? copyRewards(rewards) : String.valueOf(reward)));
        return Collections.unmodifiableMap(copy);
    }

    private static Map<String, String> copyRewards(Map<?, ?> rewards) {
        Map<String, String> copy = new LinkedHashMap<>();
        rewards.forEach((target, reward) -> copy.put(normalize(String.valueOf(target)), String.valueOf(reward)));
        return Collections.unmodifiableMap(copy);
    }

    /** Collects the parts of a definition. */
    public static final class Builder {

        private final String code;
        private final Map<String, Integer> baseStats = new LinkedHashMap<>();
        private final List<String> skins = new ArrayList<>();
        private final Map<String, Object> expActions = new LinkedHashMap<>();
        private final List<String> effects = new ArrayList<>();
        private String displayName;
        private int maxLevel = 100;
        private int expPerLevel = 10_000;
        private String statsRandom = "0";

        private Builder(String code) {
            this.code = code;
            this.displayName = code.substring(0, 1).toUpperCase(Locale.ROOT) + code.substring(1);
        }

        /**
         * Sets the name players see.
         * @param displayName The name.
         * @return This builder.
         */
        public Builder displayName(String displayName) {
            this.displayName = displayName;
            return this;
        }

        /**
         * Sets how the profession levels.
         * @param maxLevel The highest level, at least 1.
         * @param expPerLevel The EXP one level costs, at least 0.
         * @return This builder.
         */
        public Builder levels(int maxLevel, int expPerLevel) {
            this.maxLevel = maxLevel;
            this.expPerLevel = expPerLevel;
            return this;
        }

        /**
         * Sets one base stat.
         * @param stat The stat name, such as {@code strength}.
         * @param value The value.
         * @return This builder.
         */
        public Builder baseStat(String stat, int value) {
            baseStats.put(stat, value);
            return this;
        }

        /**
         * Sets the stat roll.
         * @param statsRandom The roll, such as {@code 100~120}.
         * @return This builder.
         */
        public Builder statsRandom(String statsRandom) {
            this.statsRandom = statsRandom;
            return this;
        }

        /**
         * Adds a head texture.
         * @param texture The Base64 texture.
         * @return This builder.
         */
        public Builder skin(String texture) {
            skins.add(texture);
            return this;
        }

        /**
         * Rewards an action, whatever its target.
         * @param action The action key, one of MCIdentity or of your own.
         * @param reward The EXP, a number or a range such as {@code 3~7}.
         * @return This builder.
         */
        public Builder expAction(String action, String reward) {
            expActions.put(action, reward);
            return this;
        }

        /**
         * Rewards an action by its target or amount.
         * @param action The action key, one of MCIdentity or of your own.
         * @param rewards The EXP by target, such as {@code zombie}, or by amount range, such as {@code 1~10}.
         * @return This builder.
         */
        public Builder expAction(String action, Map<String, String> rewards) {
            expActions.put(action, rewards);
            return this;
        }

        /**
         * Adds an effect that runs while the profession is worn.
         * @param effectId The id of the effect.
         * @return This builder.
         */
        public Builder effect(String effectId) {
            effects.add(effectId);
            return this;
        }

        /**
         * Builds the definition.
         * @return The definition.
         * @throws IllegalArgumentException When a value is not valid.
         */
        public ProfessionDefinition build() {
            return new ProfessionDefinition(code, displayName, maxLevel, expPerLevel, baseStats,
                statsRandom, skins, expActions, effects);
        }
    }
}
