package io.github.mcoriax.mcidentity.bukkit.config;

import org.bukkit.configuration.ConfigurationSection;

import java.io.File;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Reads the connection settings of a plugin's {@code database.type} from its
 * {@code config.yml}. MCIdentity and its add-ons share the layout of that file.
 */
public final class DatabaseOptions {

    private DatabaseOptions() {
    }

    /**
     * Reads the settings of one database type.
     *
     * <p>The SQLite file name is relative to the data folder, which is created
     * here, only when SQLite is selected.</p>
     * @param config The root of {@code config.yml}.
     * @param dataFolder The plugin's data folder.
     * @param type The configured type or one of its aliases; empty means SQLite.
     * @param defaultSqliteFile The file name used when {@code database.sqlite.file} is not set.
     * @return The settings by key.
     */
    public static Map<String, Object> read(ConfigurationSection config, File dataFolder, String type,
                                           String defaultSqliteFile) {
        String normalized = type == null ? "" : type.trim().toLowerCase(Locale.ROOT);
        ConfigurationSection section = config.getConfigurationSection(switch (normalized) {
            case "central", "central_server" -> "central_server";
            case "postgres" -> "database.postgresql";
            case "mongo" -> "database.mongodb";
            case "mariadb" -> "database.mysql";
            case "" -> "database.sqlite";
            default -> "database." + normalized;
        });
        Map<String, Object> options = section == null ? new HashMap<>() : new HashMap<>(section.getValues(false));

        if (normalized.isEmpty() || normalized.equals("sqlite")) {
            dataFolder.mkdirs();
            String fileName = options.getOrDefault("file", defaultSqliteFile).toString();
            options.put("file", new File(dataFolder, fileName).getAbsolutePath());
        }
        return options;
    }
}
