package io.github.mcoriax.mcidentity.bukkit.permission;

import io.github.mcoriax.mcidentity.api.model.IdentityStorage;
import org.bukkit.permissions.Permissible;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Every permission node MCIdentity declares, in one place.
 *
 * <p>The nodes are namespaced under {@code mcoriax.mcidentity} so all of the
 * MCIdentity plugins sit under one prefix a server owner can grant or revoke as
 * a group. Each subcommand has its own node, and {@code .*} grants everything.</p>
 *
 * <p>Every node a player needs defaults to {@code true} in {@code plugin.yml}, so a server
 * that never touches permissions lets every player use every command.</p>
 *
 * <p>Declared here rather than as string literals at each call site: a typo in a
 * literal fails open or closed silently, whereas a typo in a constant does not
 * compile.</p>
 */
public final class Permissions {

    /**
     * The prefix every node in this plugin shares.
     */
    public static final String ROOT = "mcoriax.mcidentity";

    /**
     * Grants every command in this plugin.
     */
    public static final String ALL = ROOT + ".*";

    /**
     * Permission for {@code command.use}. Granted to every player by default.
     */
    public static final String USE = ROOT + ".command.use";

    /**
     * Permission for {@code command.help}. Granted to every player by default.
     */
    public static final String HELP = ROOT + ".command.help";

    /**
     * Open the inventory of the own identity. Granted to every player by default.
     */
    public static final String INVENTORY = ROOT + ".command.inventory";

    /**
     * Open the ender chest of the own identity. Granted to every player by default.
     */
    public static final String ENDERCHEST = ROOT + ".command.enderchest";

    /**
     * Decide whether identities have an inventory. For operators by default.
     */
    public static final String INVENTORY_SET = INVENTORY + ".set";

    /**
     * Decide whether identities have an ender chest. For operators by default.
     */
    public static final String ENDERCHEST_SET = ENDERCHEST + ".set";

    /**
     * Permission for {@code command.check}. Granted to every player by default.
     */
    public static final String CHECK = ROOT + ".command.check";

    /**
     * Permission for {@code command.stats}. Granted to every player by default.
     */
    public static final String STATS = ROOT + ".command.stats";

    /**
     * Check for a newer version.
     */
    public static final String UNWEAR = ROOT + ".command.unwear";
    public static final String KEY_GIVE = ROOT + ".command.key.give";
    public static final String DROP_ON_DEATH_SET = ROOT + ".command.drop_on_death.set";
    public static final String VERSION = ROOT + ".command.version";

    /**
     * Every {@code /identity} sub-command, in help order, mapped to the node it
     * requires. {@code /identity} with no sub-command requires {@link #USE}.
     */
    public static final Map<String, String> SUB_COMMANDS = subCommands();

    private Permissions() {
    }

    /**
     * Builds the sub-command table.
     * @return An unmodifiable, insertion-ordered map of sub-command to node.
     */
    private static Map<String, String> subCommands() {
        Map<String, String> nodes = new LinkedHashMap<>();
        nodes.put("help", HELP);
        nodes.put("check", CHECK);
        nodes.put("stats", STATS);
        nodes.put("unwear", UNWEAR);
        nodes.put("key", KEY_GIVE);
        nodes.put("drop_on_death", DROP_ON_DEATH_SET);
        nodes.put(IdentityStorage.INVENTORY.key(), INVENTORY);
        nodes.put(IdentityStorage.ENDERCHEST.key(), ENDERCHEST);
        return Collections.unmodifiableMap(nodes);
    }

    /**
     * Finds the storage a sub-command is about.
     * @param subCommand The typed sub-command.
     * @return The storage, empty for another sub-command.
     */
    public static Optional<IdentityStorage> storage(String subCommand) {
        return Arrays.stream(IdentityStorage.values()).filter(storage -> storage.key().equalsIgnoreCase(subCommand)).findFirst();
    }

    /**
     * Names the node that switching a storage on or off requires.
     * @param storage The storage.
     * @return The node.
     */
    public static String setNode(IdentityStorage storage) {
        return storage == IdentityStorage.INVENTORY ? INVENTORY_SET : ENDERCHEST_SET;
    }

    /**
     * Reports whether a sender may use the command a node guards.
     * @param subject The sender being checked.
     * @param node The node the command requires.
     * @return true when the sender holds the node.
     */
    public static boolean grants(Permissible subject, String node) {
        return subject.hasPermission(node);
    }
}
