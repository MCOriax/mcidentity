package io.github.mcoriax.mcidentity.bukkit;

import io.github.mcoriax.mcidentity.api.model.ProfessionDefinition;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.MemoryConfiguration;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.logging.Logger;

/**
 * Reads professions from settings, one block for each, and registers them.
 *
 * <p><strong>Internal.</strong> Package-private; add-ons go through
 * {@link MCIdentityProvider#registerProfessions}.</p>
 */
final class ProfessionConfigLoader {

    /**
     * Profession fields the plugin reads itself; every other top-level key in a
     * profession configures an EXP action.
     */
    private static final Set<String> RESERVED_PROFESSION_KEYS = Set.of(
        "system_code", "display_name", "level", "stats", "stats_random", "skins", "effects");

    private final MCIdentityProvider provider;
    private final Logger logger;

    /**
     * Creates a loader.
     * @param provider Where the professions are registered.
     * @param logger Where loaded and skipped professions are reported.
     */
    ProfessionConfigLoader(MCIdentityProvider provider, Logger logger) {
        this.provider = provider;
        this.logger = logger;
    }

    /**
     * Registers professions in the order of their keys.
     * @param professions The content of each profession by its key.
     */
    void load(Map<String, ?> professions) {
        ConfigurationSection all = new MemoryConfiguration().createSection("professions", professions);
        for (String key : new TreeSet<>(all.getKeys(false))) {
            try {
                ConfigurationSection profession = all.getConfigurationSection(key);
                if (profession == null) {
                    throw new IllegalArgumentException("it is no block of settings");
                }
                register(key, read(key, profession));
            } catch (IllegalArgumentException e) {
                logger.warning("Skipped the profession '" + key + "': " + e.getMessage());
            }
        }
    }

    private void register(String key, ProfessionDefinition profession) {
        if (provider.registerProfession(profession)) {
            logger.info("Loaded profession config for: " + profession.displayName() + " (" + profession.code() + ")");
        } else {
            logger.info("Skipped the profession '" + key + "': the profession " + profession.code() + " already exists.");
        }
    }

    /**
     * Reads one profession. What it leaves out keeps the default of the builder.
     * @param key Its key, which is its code when it names none.
     * @param config Its content.
     * @return The profession.
     */
    static ProfessionDefinition read(String key, ConfigurationSection config) {
        ProfessionDefinition defaults = ProfessionDefinition
            .builder(config.getString("system_code", key)).build();
        return new ProfessionDefinition(
            defaults.code(),
            config.getString("display_name", defaults.displayName()),
            config.getInt("level.max", defaults.maxLevel()),
            config.getInt("level.exp_up", defaults.expPerLevel()),
            readBaseStats(config),
            config.getString("stats_random", defaults.statsRandom()),
            config.getStringList("skins"),
            readExpActions(config),
            config.getStringList("effects"));
    }

    private static Map<String, Integer> readBaseStats(ConfigurationSection config) {
        Map<String, Integer> baseStats = new LinkedHashMap<>();
        ConfigurationSection stats = config.getConfigurationSection("stats");
        if (stats != null) {
            for (String stat : stats.getKeys(false)) {
                baseStats.put(stat, stats.getInt(stat));
            }
        }
        return baseStats;
    }

    /**
     * Reads every key that is not a profession field as an EXP action.
     * @param config The profession.
     * @return The rewards by action.
     */
    private static Map<String, Object> readExpActions(ConfigurationSection config) {
        Map<String, Object> actions = new LinkedHashMap<>();
        for (String key : config.getKeys(false)) {
            if (!RESERVED_PROFESSION_KEYS.contains(key)) {
                actions.put(key, config.isConfigurationSection(key)
                    ? config.getConfigurationSection(key).getValues(false) : config.getString(key));
            }
        }
        return actions;
    }
}
