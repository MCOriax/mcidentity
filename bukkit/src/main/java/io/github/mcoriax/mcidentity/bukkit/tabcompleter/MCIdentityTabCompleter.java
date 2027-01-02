package io.github.mcoriax.mcidentity.bukkit.tabcompleter;

import io.github.mcoriax.mcidentity.bukkit.commands.utils.HandleDropOnDeathCommand;
import io.github.mcoriax.mcidentity.bukkit.commands.utils.HandleKeyCommand;
import io.github.mcoriax.mcidentity.bukkit.commands.utils.HandleStorageCommand;
import io.github.mcoriax.mcidentity.bukkit.permission.Permissions;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.function.BooleanSupplier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Tab completion for {@code /identity}.
 */
public class MCIdentityTabCompleter implements TabCompleter {

    /**
     * The {@code stats} sub-command.
     */
    private static final String SUB_STATS = "stats";

    /**
     * Placeholder suggested where the player must type a number.
     */
    private static final String AMOUNT_PLACEHOLDER = "<amount>";

    /**
     * The {@code add} action of the stats sub-command.
     */
    private static final String ADD = "add";

    /**
     * Every stat {@code /identity stats add} accepts.
     */
    public static final List<String> STAT_NAMES = List.of(
        "health", "energy", "strength", "defense", "wisdom",
        "luck", "agility", "resilience", "food");

    private final BooleanSupplier itemsAvailable;

    /**
     * Creates the completer.
     * @param itemsAvailable Whether a plugin that keeps the items of identities runs, asked at each completion.
     */
    public MCIdentityTabCompleter(BooleanSupplier itemsAvailable) {
        this.itemsAvailable = itemsAvailable;
    }

    /**
     * Provides tab completion for the /identity command.
     * @param sender The command sender.
     * @param command The command instance.
     * @param alias The command alias.
     * @param args The command arguments.
     * @return A list of completion suggestions.
     */
    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length > 1 && (!mayRun(sender, args[0]) || isHidden(args[0]))) {
            return new ArrayList<>();
        }
        return switch (args.length) {
            case 1 -> completeSubCommand(sender, args);
            case 2 -> completeSecondArgument(sender, args);
            case 3 -> (HandleStorageCommand.isSet(args) && maySwitch(sender, args[0])) || isDropOnDeathSet(args)
                ? startingWith(List.of("true", "false"), args[2]) : completeThirdArgument(sender, args);
            case 4 -> completeFourthArgument(args);
            default -> new ArrayList<>();
        };
    }

    /**
     * Suggests the sub-command itself.
     * @param sender The command sender.
     * @param args The command arguments.
     * @return The matching suggestions.
     */
    private List<String> completeSubCommand(CommandSender sender, String[] args) {
        // Only the sub-commands the sender may run are offered; the command
        // re-checks the same node, so completion is a hint and never the guard.
        List<String> subCommands = Permissions.SUB_COMMANDS.entrySet().stream()
                .filter(entry -> Permissions.grants(sender, entry.getValue()))
                .map(Map.Entry::getKey)
                .filter(subCommand -> !isHidden(subCommand))
                .collect(Collectors.toList());
        return startingWith(subCommands, args[0]);
    }

    private boolean isHidden(String subCommand) {
        return Permissions.storage(subCommand).isPresent() && !itemsAvailable.getAsBoolean();
    }

    /**
     * Reports whether the sender may run the sub-command an argument list starts with.
     * @param sender The command sender.
     * @param subCommand The typed sub-command.
     * @return true when the sub-command exists and its node is granted.
     */
    private static boolean mayRun(CommandSender sender, String subCommand) {
        String node = Permissions.SUB_COMMANDS.get(subCommand.toLowerCase(Locale.ROOT));
        return node != null && Permissions.grants(sender, node);
    }

    /**
     * Suggests the argument after the sub-command.
     * @param sender The command sender.
     * @param args The command arguments.
     * @return The matching suggestions.
     */
    private static List<String> completeSecondArgument(CommandSender sender, String[] args) {
        return switch (args[0].toLowerCase(Locale.ROOT)) {
            case SUB_STATS -> startingWith(Arrays.asList("get", ADD), args[1]);
            case HandleKeyCommand.KEY -> startingWith(List.of(HandleKeyCommand.GIVE), args[1]);
            case HandleDropOnDeathCommand.DROP_ON_DEATH -> startingWith(List.of(HandleStorageCommand.SET), args[1]);
            default -> maySwitch(sender, args[0]) ? startingWith(List.of(HandleStorageCommand.SET), args[1]) : new ArrayList<>();
        };
    }

    private static boolean maySwitch(CommandSender sender, String subCommand) {
        return Permissions.storage(subCommand).filter(storage -> Permissions.grants(sender, Permissions.setNode(storage))).isPresent();
    }

    /**
     * Suggests the stat for {@code /identity stats add}.
     * @param args The command arguments.
     * @return The matching suggestions.
     */
    private static boolean isDropOnDeathSet(String[] args) {
        return args[0].equalsIgnoreCase(HandleDropOnDeathCommand.DROP_ON_DEATH)
            && args[1].equalsIgnoreCase(HandleStorageCommand.SET);
    }

    private static List<String> completeThirdArgument(CommandSender sender, String[] args) {
        if (args[0].equalsIgnoreCase(HandleKeyCommand.KEY) && args[1].equalsIgnoreCase(HandleKeyCommand.GIVE)) {
            // Null asks the server for the names of the players the sender can see.
            return null;
        }
        if (args[0].equalsIgnoreCase(SUB_STATS) && args[1].equalsIgnoreCase(ADD)) {
            return startingWith(STAT_NAMES, args[2]);
        }
        return new ArrayList<>();
    }

    /**
     * Suggests the amount that closes {@code /identity stats add}.
     * @param args The command arguments.
     * @return The matching suggestions.
     */
    private static List<String> completeFourthArgument(String[] args) {
        if (args[0].equalsIgnoreCase(SUB_STATS) && args[1].equalsIgnoreCase(ADD)) {
            return Arrays.asList(AMOUNT_PLACEHOLDER);
        }
        return new ArrayList<>();
    }

    /**
     * Keeps the options the player has already started typing.
     * @param options The candidate suggestions.
     * @param typed What the player typed so far.
     * @return The matching options.
     */
    private static List<String> startingWith(Collection<String> options, String typed) {
        String prefix = typed.toLowerCase();
        return options.stream()
                .filter(s -> s.startsWith(prefix))
                .collect(Collectors.toList());
    }
}