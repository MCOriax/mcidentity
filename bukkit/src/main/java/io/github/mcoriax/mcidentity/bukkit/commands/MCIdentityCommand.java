package io.github.mcoriax.mcidentity.bukkit.commands;

import io.github.mcoriax.mcidentity.bukkit.key.KeyWearing;
import io.github.mcoriax.mcidentity.bukkit.commands.utils.HandleDropOnDeathCommand;
import io.github.mcoriax.mcidentity.bukkit.commands.utils.HandleKeyCommand;
import io.github.mcoriax.mcidentity.api.model.IdentitySession;
import io.github.mcoriax.mcidentity.api.model.IdentityStorage;
import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.bukkit.commands.utils.HandleStatsCommand;
import io.github.mcoriax.mcidentity.bukkit.commands.utils.HandleStorageCommand;
import io.github.mcoriax.mcidentity.bukkit.commands.utils.RenderIdentityInfo;
import io.github.mcoriax.mcidentity.bukkit.commands.utils.SendHelp;
import io.github.mcoriax.mcidentity.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.Optional;

/**
 * The {@code /identity} command: help, check, stats and the storage of an identity.
 */
public class MCIdentityCommand implements CommandExecutor {

    /**
     * The plugin instance.
     */
    private final MCIdentityLifecycle lifecycle;

    /**
     * Creates a new MCIdentityCommand.
     * @param lifecycle The services of the running plugin.
     */
    public MCIdentityCommand(MCIdentityLifecycle lifecycle) {
        this.lifecycle = lifecycle;
    }

    /**
     * Dispatches an {@code /identity} invocation to its sub-command handler.
     * @param sender The command sender; the console may only switch the storage of identities.
     * @param command The command being run.
     * @param label The alias the sender typed.
     * @param args The sub-command and its arguments.
     * @return True when the invocation was handled, false to print the usage line.
     */
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        // Asked at each call: MCMultiverse and MCRealm may start after this plugin, or stop.
        if (args.length > 0 && Permissions.storage(args[0]).isPresent() && !lifecycle.provider().areItemsAvailable()) {
            sender.sendMessage(ChatColor.RED + MCIdentityProvider.ITEMS_PLUGIN_MISSING);
            return true;
        }
        if (HandleStorageCommand.isSet(args)) {
            IdentityStorage storage = Permissions.storage(args[0]).orElseThrow();
            if (permitted(sender, Permissions.setNode(storage))) {
                HandleStorageCommand.set(lifecycle.provider(), sender, storage, args);
            }
            return true;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase(HandleKeyCommand.KEY)) {
            if (permitted(sender, Permissions.KEY_GIVE)) {
                HandleKeyCommand.give(lifecycle, sender, args);
            }
            return true;
        }
        if (args.length > 0 && args[0].equalsIgnoreCase(HandleDropOnDeathCommand.DROP_ON_DEATH)) {
            if (permitted(sender, Permissions.DROP_ON_DEATH_SET)) {
                HandleDropOnDeathCommand.set(lifecycle.provider(), sender, args);
            }
            return true;
        }
        if (!(sender instanceof Player player)) {
            sender.sendMessage(ChatColor.RED + "This command can only be used by players.");
            return true;
        }

        if (args.length == 0) {
            if (permitted(player, Permissions.USE)) {
                SendHelp.execute(lifecycle.provider(), player);
            }
            return true;
        }

        String subCommand = args[0].toLowerCase(Locale.ROOT);
        String node = Permissions.SUB_COMMANDS.get(subCommand);
        if (node == null) {
            return false;
        }
        if (!permitted(player, node)) {
            return true;
        }

        return switch (subCommand) {
            case "help" -> handled(() -> SendHelp.execute(lifecycle.provider(), player));
            case "unwear" -> handled(() -> new KeyWearing(lifecycle).unwear(player));
            case "check" -> handled(() -> handleCheck(player));
            case "stats" -> handled(() -> HandleStatsCommand.execute(lifecycle, player, args));
            case "inventory", "enderchest" -> handled(() -> HandleStorageCommand.open(lifecycle.provider(), player,
                Permissions.storage(subCommand).orElseThrow(), args));
            default -> false;
        };
    }

    /**
     * Checks a node and tells the sender when it is missing.
     * @param sender Who issued the command.
     * @param node The node the command requires.
     * @return true when the sender may run the command.
     */
    private static boolean permitted(CommandSender sender, String node) {
        if (Permissions.grants(sender, node)) {
            return true;
        }
        sender.sendMessage(ChatColor.RED + "You do not have permission to use this command!");
        return false;
    }

    /**
     * Runs a sub-command that always counts as handled.
     * @param subCommand The sub-command body.
     * @return Always true, so the usage line is not printed.
     */
    private static boolean handled(Runnable subCommand) {
        subCommand.run();
        return true;
    }

    /**
     * Handles {@code /identity check}, describing the player's stats.
     * @param player The player who issued the command.
     */
    private void handleCheck(Player player) {
        Optional<IdentitySession> session = lifecycle.provider().getSession(player.getUniqueId());
        if (session.isEmpty()) {
            player.sendMessage(ChatColor.RED + "You are not wearing an identity key.");
            return;
        }
        RenderIdentityInfo.execute(player, session.get());
    }
}
