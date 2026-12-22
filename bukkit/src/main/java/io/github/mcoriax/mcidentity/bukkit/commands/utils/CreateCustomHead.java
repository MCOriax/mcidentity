package io.github.mcoriax.mcidentity.bukkit.commands.utils;

import io.github.mcengine.mclibs.bukkit.item.SkullTextures;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;

public class CreateCustomHead {
    /**
     * Create a custom player head item stack.
     * @param texture The texture string (Base64).
     * @param name The item name.
     * @return The created ItemStack.
     */
    public static ItemStack execute(String texture, String name) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            SkullTextures.apply(meta, texture);
            head.setItemMeta(meta);
        }
        return head;
    }
}
