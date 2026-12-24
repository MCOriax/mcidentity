package io.github.mcoriax.mcidentity.bukkit;

import io.github.mcoriax.mcidentity.api.model.ProfessionDefinition;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

/**
 * Reads the profession files of a folder and registers them, one YAML file per
 * profession.
 *
 * <p><strong>Internal.</strong> Package-private; add-ons go through
 * {@link MCIdentityProvider#registerProfessions}.</p>
 */
final class ProfessionConfigLoader {

    /**
     * Profession fields the plugin reads itself; every other top-level key in a
     * profession file configures an EXP action.
     */
    private static final Set<String> RESERVED_PROFESSION_KEYS = Set.of(
        "system_code", "display_name", "level", "stats", "stats_random", "skins", "effects");

    private final MCIdentityProvider provider;
    private final Logger logger;

    /**
     * Creates a loader.
     * @param provider Where the professions are registered.
     * @param logger Where loaded and skipped files are reported.
     */
    ProfessionConfigLoader(MCIdentityProvider provider, Logger logger) {
        this.provider = provider;
        this.logger = logger;
    }

    /**
     * Registers every {@code .yml} file of a folder as a profession, by file name.
     * @param folder The folder; one that does not exist holds no professions.
     */
    void load(File folder) {
        File[] files = folder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) return;

        Arrays.sort(files);
        for (File file : files) {
            try {
                register(file, read(file));
            } catch (IOException | InvalidConfigurationException | IllegalArgumentException e) {
                logger.warning("Skipped " + file + ": " + e.getMessage());
            }
        }
    }

    private void register(File file, ProfessionDefinition profession) {
        if (provider.registerProfession(profession)) {
            logger.info("Loaded profession config for: " + profession.displayName() + " (" + profession.code() + ")");
        } else {
            logger.info("Skipped " + file + ": the profession " + profession.code() + " already exists.");
        }
    }

    /**
     * Reads one profession file. What it leaves out keeps the default of the builder.
     * @param file The file.
     * @return The profession.
     */
    static ProfessionDefinition read(File file) throws IOException, InvalidConfigurationException {
        YamlConfiguration config = new YamlConfiguration();
        config.load(file);

        ProfessionDefinition defaults = ProfessionDefinition
            .builder(config.getString("system_code", file.getName().replace(".yml", ""))).build();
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
     * @param config The profession file.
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
