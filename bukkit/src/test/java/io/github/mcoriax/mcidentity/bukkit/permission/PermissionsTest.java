package io.github.mcoriax.mcidentity.bukkit.permission;

import io.github.mcoriax.mcidentity.api.model.IdentityStorage;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.permissions.Permissible;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Proves every node {@link Permissions} checks is declared in
 * {@code plugin.yml}, that the wildcard lists every child, and how the
 * profession wearing nodes are checked.
 */
class PermissionsTest {

    /**
     * The nodes that must default to operators only.
     */
    private static final Set<String> OPERATOR_NODES = Set.of(Permissions.ALL, Permissions.VERSION,
        Permissions.INVENTORY_SET, Permissions.ENDERCHEST_SET);

    /**
     * Reads the {@code permissions} section of {@code plugin.yml}.
     * @return The section, keyed by node.
     * @throws IOException When the file cannot be read.
     * @throws InvalidConfigurationException When the file is not valid YAML.
     */
    private static ConfigurationSection declaredPermissions()
            throws IOException, InvalidConfigurationException {
        Path file = Path.of("src", "main", "resources", "plugin.yml");
        YamlConfiguration yaml = new YamlConfiguration();
        // Node names contain dots, so the path separator must be something else.
        yaml.options().pathSeparator('/');
        yaml.loadFromString(Files.readString(file));
        ConfigurationSection permissions = yaml.getConfigurationSection("permissions");
        assertNotNull(permissions, "plugin.yml declares no permissions");
        return permissions;
    }

    /**
     * Lists every node constant on {@link Permissions}.
     * @return The node values, the bare prefix excluded.
     * @throws IllegalAccessException Never; the fields are public.
     */
    private static List<String> declaredNodes() throws IllegalAccessException {
        List<String> nodes = new ArrayList<>();
        for (Field field : Permissions.class.getFields()) {
            if (Modifier.isStatic(field.getModifiers()) && field.getType() == String.class
                    && !field.getName().equals("ROOT")) {
                nodes.add((String) field.get(null));
            }
        }
        return nodes;
    }

    /**
     * Builds a sender holding exactly the given nodes.
     * @param held The nodes the sender holds.
     * @return A permissible answering only for those nodes.
     */
    private static Permissible holding(String... held) {
        Set<String> nodes = Set.of(held);
        return (Permissible) Proxy.newProxyInstance(Permissible.class.getClassLoader(),
                new Class<?>[]{Permissible.class},
                (proxy, method, args) -> method.getName().equals("hasPermission")
                        && args[0] instanceof String node && nodes.contains(node));
    }

    @Test
    void everyNodeIsDeclaredWithDescriptionAndDefault() throws Exception {
        ConfigurationSection permissions = declaredPermissions();
        for (String node : declaredNodes()) {
            ConfigurationSection entry = permissions.getConfigurationSection(node);
            assertNotNull(entry, "plugin.yml does not declare " + node);
            assertFalse(entry.getString("description", "").isBlank(), node + " has no description");
            String expected = OPERATOR_NODES.contains(node) ? "op" : "true";
            assertEquals(expected, entry.getString("default"), node + " default");
        }
    }

    @Test
    void wildcardListsEveryNode() throws Exception {
        ConfigurationSection permissions = declaredPermissions();
        ConfigurationSection all = permissions.getConfigurationSection(Permissions.ALL + "/children");
        assertNotNull(all, "wildcard has no children");
        for (String node : Permissions.SUB_COMMANDS.values()) {
            assertTrue(all.getBoolean(node), "wildcard misses " + node);
        }
        assertTrue(all.getBoolean(Permissions.USE), "wildcard misses " + Permissions.USE);
        assertTrue(all.getBoolean(Permissions.VERSION), "wildcard misses " + Permissions.VERSION);
        for (IdentityStorage storage : IdentityStorage.values()) {
            assertTrue(all.getBoolean(Permissions.setNode(storage)), "wildcard misses " + Permissions.setNode(storage));
        }
        assertTrue(all.getBoolean(Permissions.PROFESSION_ALL), "wildcard misses " + Permissions.PROFESSION_ALL);
    }

    @Test
    void grantsChecksTheNodeItself() {
        Permissible player = holding(Permissions.WEAR);

        assertTrue(Permissions.grants(player, Permissions.WEAR));
        assertFalse(Permissions.grants(player, Permissions.UNWEAR));
    }

    @Test
    void wearingNeedsTheWildcardOrTheProfessionNode() {
        Permissible everything = holding(Permissions.PROFESSION_ALL);
        Permissible minerOnly = holding("mcoriax.mcidentity.profession.miner");
        Permissible nothing = holding();

        assertTrue(Permissions.canWear(everything, "fighter"));
        assertTrue(Permissions.canWear(minerOnly, "miner"));
        assertFalse(Permissions.canWear(minerOnly, "fighter"));
        assertTrue(Permissions.canWear(nothing, "player"), "the base profession is always wearable");
        assertFalse(Permissions.canWear(nothing, "miner"));
    }

    @Test
    void everySubCommandHasItsOwnNode() {
        assertEquals(Permissions.SUB_COMMANDS.size(), Set.copyOf(Permissions.SUB_COMMANDS.values()).size());
        assertEquals(Permissions.WEAR, Permissions.SUB_COMMANDS.get("wear"));
        assertEquals(Permissions.UNWEAR, Permissions.SUB_COMMANDS.get("unwear"));
    }
}
