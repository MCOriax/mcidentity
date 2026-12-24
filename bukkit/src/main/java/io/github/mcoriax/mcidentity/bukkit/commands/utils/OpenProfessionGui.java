package io.github.mcoriax.mcidentity.bukkit.commands.utils;

import io.github.mcoriax.mcidentity.api.model.ProfessionDefinition;
import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentity.common.BaseProfession;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;

/**
 * Opens the profession list, where a click wears the profession.
 *
 * <p>Every registered profession is shown, the base profession first, each
 * marked as worn, wearable, or locked by permission. The profession code rides
 * on the item itself, so a click never depends on the list's order.</p>
 */
public final class OpenProfessionGui {

    /**
     * The GUI title, which the click listener routes on.
     */
    public static final String TITLE = "Professions";

    /**
     * The inventory size: five rows of professions and a bottom row of controls.
     */
    public static final int SIZE = 54;

    /**
     * The slot of the back button.
     */
    public static final int BACK_SLOT = 49;

    /**
     * The most professions the list shows.
     */
    private static final int MAX_PROFESSIONS = 45;

    /**
     * The back button's head texture when textures.yml has none.
     */
    private static final String DEFAULT_BACK_TEXTURE =
        "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZGNlYzgwN2RjYzE0MzYzMzRmZDRkYzlhYjM0OTM0MmY2YzUyYzllN2IyYmYzNDY3MTJkYjcyYTBkNmQ3YTQifX19";

    private OpenProfessionGui() {
    }

    /**
     * The key the profession code is stored under on each list item.
     * @param lifecycle The services of the running plugin.
     * @return The key.
     */
    public static NamespacedKey professionKey(MCIdentityLifecycle lifecycle) {
        return new NamespacedKey(lifecycle.plugin(), "profession_code");
    }

    /**
     * Opens the profession list for a player.
     * @param lifecycle The services of the running plugin.
     * @param player The player to open it for.
     */
    public static void execute(MCIdentityLifecycle lifecycle, Player player) {
        lifecycle.scheduler().runForEntity(player, () -> {
            Inventory gui = Bukkit.createInventory(player, SIZE, TITLE);
            String worn = lifecycle.provider().getActiveProfession(player.getUniqueId()).orElse(BaseProfession.CODE);
            NamespacedKey key = professionKey(lifecycle);

            int slot = 0;
            for (ProfessionDefinition profession : lifecycle.provider().getProfessions()) {
                if (slot >= MAX_PROFESSIONS) {
                    break;
                }
                gui.setItem(slot++, professionItem(player, key, profession, worn));
            }

            gui.setItem(BACK_SLOT, CreateCustomHead.execute(backTexture(lifecycle), ChatColor.YELLOW + "Back"));
            player.openInventory(gui);
        });
    }

    private static String backTexture(MCIdentityLifecycle lifecycle) {
        String texture = lifecycle.textures().getString("gui.buttons.back");
        if (texture == null) {
            lifecycle.plugin().getLogger().warning("Back button texture missing in textures.yml! Using fallback.");
            return DEFAULT_BACK_TEXTURE;
        }
        return texture;
    }

    /**
     * Builds one profession entry.
     * @param player The viewing player.
     * @param key The key the code is stored under.
     * @param profession The profession.
     * @param worn The code of the profession the player wears.
     * @return The entry item.
     */
    private static ItemStack professionItem(Player player, NamespacedKey key, ProfessionDefinition profession, String worn) {
        String code = profession.code();
        List<String> lore = new ArrayList<>();
        ChatColor nameColor;
        if (code.equalsIgnoreCase(worn)) {
            nameColor = ChatColor.GREEN;
            lore.add(ChatColor.GREEN + "Currently worn");
            if (!BaseProfession.isBaseProfession(code)) {
                lore.add(ChatColor.GRAY + "Click to take it off.");
            }
        } else if (Permissions.canWear(player, code)) {
            nameColor = ChatColor.AQUA;
            lore.add(ChatColor.GRAY + "Click to wear.");
        } else {
            nameColor = ChatColor.DARK_GRAY;
            lore.add(ChatColor.RED + "Locked");
        }

        ItemStack item = ProfessionHeads.build(player, profession, nameColor + profession.displayName(), lore);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.getPersistentDataContainer().set(key, PersistentDataType.STRING, code);
            item.setItemMeta(meta);
        }
        return item;
    }
}
