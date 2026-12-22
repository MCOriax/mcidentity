package io.github.mcoriax.mcidentity.engine;

import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Modifier;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Contract tests for the {@link MCIdentityEnginePlugin} entry point.
 * <p>
 * The plugin wires Bukkit services that need a live server, so rather than
 * booting one we assert the structural contract a server relies on: a concrete,
 * public {@link JavaPlugin} that declares the enable/disable lifecycle hooks.
 * </p>
 */
class MCIdentityEnginePluginTest {

    @Test
    @DisplayName("MCIdentityEnginePlugin is a concrete JavaPlugin exposing lifecycle hooks")
    void pluginContract() throws NoSuchMethodException {
        Class<MCIdentityEnginePlugin> type = MCIdentityEnginePlugin.class;

        assertTrue(JavaPlugin.class.isAssignableFrom(type), "plugin must extend JavaPlugin");
        assertTrue(Modifier.isPublic(type.getModifiers()), "plugin must be public");
        assertFalse(Modifier.isAbstract(type.getModifiers()), "plugin must be instantiable");
        assertNotNull(type.getMethod("onEnable"));
        assertNotNull(type.getMethod("onDisable"));
    }
}
