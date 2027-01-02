package io.github.mcoriax.mcidentity.bukkit.key;

import io.github.mcoriax.mcidentity.api.model.KeyCause;
import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.bukkit.event.MCIdentityKeyUnwearEvent;
import io.github.mcoriax.mcidentity.bukkit.event.MCIdentityKeyWearEvent;
import io.github.mcoriax.mcidentity.bukkit.util.LiveValues;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;
import java.util.logging.Level;

/** Moves a key between the item and the player, so that neither a quit nor a failed write loses one. */
public final class KeyWearing {

    private static final String FAILED = ChatColor.RED + "Your identity key could not be changed. Please try again.";

    private final MCIdentityLifecycle lifecycle;

    public KeyWearing(MCIdentityLifecycle lifecycle) {
        this.lifecycle = lifecycle;
    }

    /** Wears first and takes the item after: an item left behind is worth nothing, a lost one is the whole key. */
    public void wear(Player player, UUID keyUuid) {
        UUID playerUuid = player.getUniqueId();
        lifecycle.provider().wearKey(playerUuid, keyUuid, LiveValues.read(player))
            .whenComplete((worn, error) -> {
                if (error != null) {
                    report(player, error);
                    return;
                }
                lifecycle.scheduler().runForEntity(player, () -> {
                    if (!worn) {
                        player.sendMessage(ChatColor.RED + "You cannot wear this key: you wear one already, "
                            + "or this one is worn or unknown.");
                    } else if (take(player, keyUuid)) {
                        Bukkit.getPluginManager().callEvent(new MCIdentityKeyWearEvent(player, keyUuid));
                        player.sendMessage(ChatColor.GREEN + "You wear the identity key now.");
                    } else {
                        // Dropped or given away while the storage answered.
                        lifecycle.provider().unwearKey(playerUuid, KeyCause.UNDONE);
                    }
                }, () -> {
                    if (worn) {
                        lifecycle.provider().unwearKey(playerUuid, KeyCause.UNDONE);
                    }
                });
            });
    }

    /** Takes the key off and hands the item back. */
    public void unwear(Player player) {
        UUID playerUuid = player.getUniqueId();
        lifecycle.provider().getSession(playerUuid).ifPresent(session -> LiveValues.save(player, session));
        lifecycle.provider().unwearKey(playerUuid, KeyCause.COMMAND).whenComplete((key, error) -> {
            if (error != null) {
                report(player, error);
                return;
            }
            lifecycle.scheduler().runForEntity(player, () -> {
                if (key.isEmpty()) {
                    player.sendMessage(ChatColor.RED + "You are not wearing an identity key.");
                    return;
                }
                give(player, IdentityKeyItem.create(key.get()));
                Bukkit.getPluginManager().callEvent(
                    new MCIdentityKeyUnwearEvent(player, key.get(), KeyCause.COMMAND));
                lifecycle.provider().refreshDisplay(playerUuid);
                player.sendMessage(ChatColor.GREEN + "You took the identity key off.");
            }, () -> key.ifPresent(worn -> lifecycle.provider().wearKey(playerUuid, worn, session -> session)
                // Left before the item could be handed over: they keep wearing it.
                .thenRun(() -> lifecycle.provider().removeSession(playerUuid))));
        });
    }

    /** Puts an item in the inventory, or at the feet of a player whose inventory is full. */
    public static void give(Player player, ItemStack item) {
        player.getInventory().addItem(item).values()
            .forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
    }

    private static boolean take(Player player, UUID keyUuid) {
        ItemStack[] contents = player.getInventory().getContents();
        for (int slot = 0; slot < contents.length; slot++) {
            if (IdentityKeyItem.keyOf(contents[slot]).filter(keyUuid::equals).isPresent()) {
                contents[slot].setAmount(contents[slot].getAmount() - 1);
                player.getInventory().setItem(slot, contents[slot]);
                return true;
            }
        }
        return false;
    }

    private void report(Player player, Throwable error) {
        lifecycle.plugin().getLogger().log(Level.WARNING, "Failed to change the key of " + player.getName(), error);
        lifecycle.scheduler().runForEntity(player, () -> player.sendMessage(FAILED));
    }
}
