package io.github.mcoriax.mcidentity.bukkit.commands.utils;

import io.github.mcengine.mclibs.bukkit.item.SkullTextures;
import io.github.mcoriax.mcidentity.api.model.ProfessionDefinition;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

import java.util.List;

/**
 * Builds the head item that stands for a profession in the GUIs.
 */
public final class ProfessionHeads {

    private ProfessionHeads() {
    }

    /**
     * Builds a head for a profession: its first configured skin, or the
     * player's own head when the profession declares none.
     * @param player The player viewing the GUI.
     * @param profession The profession.
     * @param name The display name to give the item.
     * @param lore The lore lines.
     * @return The head item.
     */
    public static ItemStack build(Player player, ProfessionDefinition profession, String name, List<String> lore) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        if (head.getItemMeta() instanceof SkullMeta meta) {
            if (!profession.skins().isEmpty()) {
                SkullTextures.apply(meta, profession.skins().getFirst());
            } else {
                meta.setOwningPlayer(player);
            }
            meta.setDisplayName(name);
            meta.setLore(lore);
            head.setItemMeta(meta);
        }
        return head;
    }
}
