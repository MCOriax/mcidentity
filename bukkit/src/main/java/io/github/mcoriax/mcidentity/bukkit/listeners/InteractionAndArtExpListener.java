package io.github.mcoriax.mcidentity.bukkit.listeners;

import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.bukkit.util.BlockMark;
import io.github.mcoriax.mcidentity.bukkit.util.CooldownTracker;
import io.github.mcoriax.mcidentity.bukkit.util.ExpAction;
import io.github.mcoriax.mcidentity.bukkit.util.ExperienceManager;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Jukebox;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sheep;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

import java.util.UUID;

/**
 * Handles interaction and art related EXP actions:
 * {@code play_music_disc}, {@code dye_item}, {@code carve_pumpkin} and {@code ring_bell}.
 *
 * <p>Jukebox rewards only fire when inserting a disc into an empty jukebox, pumpkin
 * carving is flagged per block to block the place/carve/break/replace farm, and bell
 * ringing and sheep dyeing are rate-limited per player.</p>
 */
public class InteractionAndArtExpListener implements Listener {

    private final MCIdentityLifecycle lifecycle;
    private final ExperienceManager exp;

    /**
     * Cooldown for bell-ring rewards.
     */
    private final CooldownTracker bellCooldown = new CooldownTracker(5_000L);
    /**
     * Cooldown for sheep-dye rewards.
     */
    private final CooldownTracker dyeCooldown = new CooldownTracker(3_000L);
    /**
     * Cooldown for music disc rewards: a disc can be taken out and put in again.
     */
    private final CooldownTracker discCooldown = new CooldownTracker(60_000L);

    /**
     * Creates the listener.
     * @param lifecycle The services of the running plugin.
     */
    public InteractionAndArtExpListener(MCIdentityLifecycle lifecycle) {
        this.lifecycle = lifecycle;
        this.exp = lifecycle.experience();
    }

    /**
     * Routes block right-clicks to the jukebox, pumpkin and bell handlers.
     * @param event The player interact event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND) {
            return;
        }

        Block block = event.getClickedBlock();
        if (block == null) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        Material blockType = block.getType();

        if (blockType == Material.JUKEBOX) {
            handleJukebox(player, block, item);
        } else if (blockType == Material.PUMPKIN) {
            handleCarvePumpkin(player, block, item);
        } else if (blockType == Material.BELL) {
            handleRingBell(player);
        }
    }

    /**
     * Awards EXP when a player dyes a sheep.
     * @param event The player interact entity event.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onDyeEntity(PlayerInteractEntityEvent event) {
        if (event.getHand() != EquipmentSlot.HAND || !(event.getRightClicked() instanceof Sheep)) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack item = player.getInventory().getItemInMainHand();
        if (!item.getType().name().endsWith("_DYE")) {
            return;
        }
        if (!dyeCooldown.tryAcquire(player.getUniqueId())) {
            return;
        }

        exp.awardExp(player, ExpAction.DYE_ITEM, item.getType().name().toLowerCase());
    }

    /**
     * Awards EXP for inserting a music disc into an empty jukebox.
     * @param player The interacting player.
     * @param block The jukebox block.
     * @param item The item used.
     */
    private void handleJukebox(Player player, Block block, ItemStack item) {
        if (item == null || !item.getType().name().startsWith("MUSIC_DISC_")) {
            return;
        }
        // A jukebox that already holds a disc would eject it instead of playing.
        if (holdsDisc(block)) {
            return;
        }
        // The click is not always used, for example while sneaking, so look whether the disc went in.
        lifecycle.scheduler().runForEntityLater(player, () -> {
            if (holdsDisc(block) && discCooldown.tryAcquire(player.getUniqueId())) {
                exp.awardExp(player, ExpAction.PLAY_MUSIC_DISC);
            }
        }, 1L);
    }

    private static boolean holdsDisc(Block block) {
        return block.getState() instanceof Jukebox jukebox && jukebox.hasRecord();
    }

    /**
     * Awards EXP for carving an uncarved pumpkin with shears.
     * @param player The interacting player.
     * @param block The pumpkin block.
     * @param item The item used.
     */
    private void handleCarvePumpkin(Player player, Block block, ItemStack item) {
        if (item == null || item.getType() != Material.SHEARS) {
            return;
        }
        BlockMark.CARVED.payOnce(block, () -> exp.awardExp(player, ExpAction.CARVE_PUMPKIN));
    }

    /**
     * Awards EXP for ringing a bell, respecting a per-player cooldown.
     * @param player The interacting player.
     */
    private void handleRingBell(Player player) {
        if (!bellCooldown.tryAcquire(player.getUniqueId())) {
            return;
        }

        exp.awardExp(player, ExpAction.RING_BELL);
    }

    /**
     * Clears tracked cooldown state when a player leaves the server.
     * @param event The player quit event.
     */
    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        UUID id = event.getPlayer().getUniqueId();
        bellCooldown.clear(id);
        dyeCooldown.clear(id);
        discCooldown.clear(id);
    }
}
