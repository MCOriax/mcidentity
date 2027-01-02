package io.github.mcoriax.mcidentity.bukkit.commands.utils;

import io.github.mcengine.mclibs.common.text.ErrorText;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

import java.util.Locale;

/** {@code /identity drop_on_death set <true|false>}. */
public final class HandleDropOnDeathCommand {

    public static final String DROP_ON_DEATH = "drop_on_death";

    private HandleDropOnDeathCommand() {
    }

    public static void set(MCIdentityProvider provider, CommandSender sender, String[] args) {
        String value = args.length == 3 && args[1].equalsIgnoreCase(HandleStorageCommand.SET)
            ? args[2].toLowerCase(Locale.ROOT) : "";
        if (!value.equals("true") && !value.equals("false")) {
            sender.sendMessage(ChatColor.RED + "Usage: /identity drop_on_death set <true|false>");
            return;
        }
        boolean enabled = Boolean.parseBoolean(value);
        provider.setDropOnDeath(enabled).whenComplete((done, error) -> sender.sendMessage(error == null
            ? ChatColor.GREEN + (enabled ? "A player who dies drops their identity key now."
                : "A player keeps their identity key on death now.")
            : ChatColor.RED + "It was not saved: " + ErrorText.of(error)));
    }
}
