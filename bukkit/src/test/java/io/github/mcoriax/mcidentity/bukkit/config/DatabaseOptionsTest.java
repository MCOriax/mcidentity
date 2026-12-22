package io.github.mcoriax.mcidentity.bukkit.config;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseOptionsTest {

    @TempDir
    private Path temp;

    private final YamlConfiguration config = new YamlConfiguration();

    private Map<String, Object> read(String type) {
        return DatabaseOptions.read(config, temp.resolve("data").toFile(), type, "default.db");
    }

    @Test
    void sqliteFileIsInsideTheDataFolder() {
        File folder = temp.resolve("data").toFile();
        assertEquals(new File(folder, "default.db").getAbsolutePath(), read(null).get("file"));
        assertTrue(folder.isDirectory());

        config.set("database.sqlite.file", "own.db");
        assertEquals(new File(folder, "own.db").getAbsolutePath(), read(" SQLite ").get("file"));
    }

    @Test
    void everyTypeReadsItsOwnSection() {
        config.set("database.mysql.host", "my");
        config.set("database.postgresql.host", "pg");
        config.set("database.mongodb.uri", "mongo");
        config.set("central_server.url", "http://central");

        assertEquals(Map.of("host", "my"), read("mysql"));
        assertEquals(Map.of("host", "my"), read("mariadb"));
        assertEquals(Map.of("host", "pg"), read("postgresql"));
        assertEquals(Map.of("host", "pg"), read("postgres"));
        assertEquals(Map.of("uri", "mongo"), read("mongodb"));
        assertEquals(Map.of("uri", "mongo"), read("mongo"));
        assertEquals(Map.of("url", "http://central"), read("central"));
        assertEquals(Map.of("url", "http://central"), read("central_server"));
        assertFalse(temp.resolve("data").toFile().exists(), "only SQLite needs the data folder");
    }

    @Test
    void aMissingSectionReadsAsNoSettings() {
        assertEquals(Map.of(), read("oracle"));
    }
}
