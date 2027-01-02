package io.github.mcoriax.mcidentity.bukkit.key;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * The item of an identity key. The storage says who wears a key, so a copy of the item gives nobody a second one.
 */
public final class IdentityKeyItem {

    private static final NamespacedKey KEY = new NamespacedKey("mcidentity", "identity_key");

    private IdentityKeyItem() {
    }

    /**
     * @param keyUuid The key the item stands for.
     * @return One item of it.
     */
    public static ItemStack create(UUID keyUuid) {
        ItemStack item = new ItemStack(Material.PLAYER_HEAD);
        ItemMeta meta = item.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Identity Key");
        meta.setLore(List.of(ChatColor.GRAY + "Right click to wear it.",
            ChatColor.DARK_GRAY + keyUuid.toString().substring(0, 8)));
        meta.getPersistentDataContainer().set(KEY, PersistentDataType.STRING, keyUuid.toString());
        item.setItemMeta(meta);
        return item;
    }

    /**
     * @param item Any item, or null.
     * @return The key it stands for, or empty when it is no identity key.
     */
    public static Optional<UUID> keyOf(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return Optional.empty();
        }
        String stored = item.getItemMeta().getPersistentDataContainer().get(KEY, PersistentDataType.STRING);
        return Optional.ofNullable(stored).map(UUID::fromString);
    }
}
