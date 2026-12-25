package io.github.mcoriax.mcidentity.bukkit.visual;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformTask;
import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.api.model.ProfessionDefinition;
import io.github.mcoriax.mcidentity.bukkit.listeners.utils.BuildProfessionNameTag;
import io.github.mcoriax.mcidentity.bukkit.util.LiveValues;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Shows every online player their session: the action bar, the name tag, and the
 * health and food bars. The same half-second refresh heals them over time. The
 * client gets a packet only for what changed.
 */
public final class IdentityVisuals {

    private static final long REFRESH_MILLIS = 500L;

    /** An unchanged action bar is sent again after this time, before the client fades it out. */
    private static final long ACTION_BAR_MILLIS = 2000L;

    /**
     * Format rendering a ratio as a whole-number percentage.
     */
    private static final String PERCENT_FORMAT = "%.0f%%";

    private final MCIdentityProvider provider;
    private final PlatformScheduler scheduler;

    /**
     * When each player last healed, in epoch milliseconds.
     */
    private final Map<UUID, Long> lastRegenTime = new ConcurrentHashMap<>();

    /** The action bar each player got last. */
    private final Map<UUID, ActionBar> actionBars = new ConcurrentHashMap<>();

    /** The names each player got last. */
    private final Map<UUID, Names> names = new ConcurrentHashMap<>();

    private PlatformTask refreshTask;

    private record ActionBar(String text, long sentAt) {
    }

    /** The tag that was set, and how the server gives it back, which can be another string for the same name. */
    private record Names(String tag, String displayName, String listName) {
    }

    /**
     * Creates the service, without starting it.
     * @param provider The provider.
     * @param scheduler The plugin's scheduler.
     */
    public IdentityVisuals(MCIdentityProvider provider, PlatformScheduler scheduler) {
        this.provider = provider;
        this.scheduler = scheduler;
    }

    /** Starts refreshing every online player. */
    public void start() {
        refreshTask = scheduler.runAsyncTimer(() -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                update(player);
            }
        }, REFRESH_MILLIS, REFRESH_MILLIS);
    }

    /** Stops refreshing. */
    public void stop() {
        if (refreshTask != null) {
            refreshTask.cancel();
        }
    }

    /**
     * Drops what is kept for a player who left.
     * @param playerUuid The player's UUID.
     */
    public void forget(UUID playerUuid) {
        lastRegenTime.remove(playerUuid);
        actionBars.remove(playerUuid);
        names.remove(playerUuid);
    }

    /**
     * Refreshes one player now. A player without a loaded session is left alone.
     * @param player The player.
     */
    public void update(Player player) {
        provider.getSession(player.getUniqueId()).ifPresent(session -> update(player, session));
    }

    /**
     * Updates the player's profession visuals (Action Bar, Name Tag, Health/Hunger Bars).
     * @param player The player.
     * @param session The active profession session.
     */
    private void update(Player player, ActiveProfessionSession session) {
        // 1. Action Bar
        // Percentages are clamped to [0, 100] and guard against a zero max, so
        // the action bar never renders NaN, a negative value, or above 100%.
        double hpPercent = percent(session.currentHealth(), session.stats().getHealth());
        double energyPercent = percent(session.currentEnergy(), session.stats().getEnergy());
        double foodPercent = percent(session.currentFood(), session.stats().getFood());

        String professionCode = session.professionCode();
        ProfessionDefinition profession = provider.getProfession(professionCode);
        String professionName = profession.displayName();

        int currentLevel = session.progress().getLevel();
        int maxLevel = profession.maxLevel();
        String levelDisplayString = (currentLevel >= maxLevel) ? "MAX" : String.valueOf(currentLevel);

        String healthDisplay = String.format(PERCENT_FORMAT, hpPercent);
        String foodDisplay = String.format(PERCENT_FORMAT, foodPercent);
        String energyDisplay = String.format(PERCENT_FORMAT, energyPercent);
        String sep = ChatColor.GRAY + " | ";
        String actionBar = ChatColor.GREEN + levelDisplayString
                + sep
                + ChatColor.WHITE + "[" + professionName + "]"
                + sep
                + ChatColor.RED + "HP: " + healthDisplay
                + sep
                + ChatColor.GOLD + "Food: " + foodDisplay
                + sep
                + ChatColor.BLUE + "Energy: " + energyDisplay;
        sendActionBar(player, actionBar);

        // 2. Name Tag & Tab List
        // Built from the shared tag helper so the periodic refresh here and the
        // instant refresh on wear/unwear always agree on the string.
        String nameTag = BuildProfessionNameTag.execute(provider, player, professionCode);

        // 3. Scale Health Bar and Hunger Bar
        // Must run on main thread
        scheduler.runForEntity(player, () -> applyLiveVisuals(player, nameTag));
    }

    /**
     * Writes the name tag and the vanilla health and hunger bars on the thread
     * that owns the player.
     *
     * <p>The live session is re-read here rather than reusing the values the
     * caller captured. update is often scheduled from an async tick, and
     * a profession swap can replace the session in between;
     * writing the captured values back would corrupt the freshly loaded session
     * — leaving current health/food above the new max (&gt;100%) or stuck at the
     * fatal-blow 0%. Every write below is based on the live session and clamped
     * to its current maximums.</p>
     *
     * @param player The player to update.
     * @param nameTag The name tag the player should be showing.
     */
    private void applyLiveVisuals(Player player, String nameTag) {
        if (player.isDead()) {
            return;
        }

        applyNameTag(player, nameTag);

        ActiveProfessionSession live = provider.getSession(player.getUniqueId()).orElse(null);
        if (live == null) {
            return;
        }

        double liveMaxHealth = live.stats().getHealth();
        double liveMaxFood = live.stats().getFood();
        double liveCurrentHealth = LiveValues.healthOf(player, live);
        double liveCurrentFood = clamp(live.currentFood(), 0.0, liveMaxFood);

        // Health Hijack Fix. A curse or another plugin may have changed how much the bar holds.
        if (live.currentHealth() <= 0) {
            provider.updateHealth(player.getUniqueId(), liveCurrentHealth);
        }
        double healthBar = LiveValues.maxHealthBar(player);
        double vanillaHealth = (percent(liveCurrentHealth, liveMaxHealth) / 100.0) * healthBar;
        double shownHealth = clamp(vanillaHealth, Math.min(0.1, healthBar), healthBar);
        // The server keeps health as a float.
        if ((float) shownHealth != (float) player.getHealth()) {
            player.setHealth(shownHealth);
        }

        // Hunger Hijack Fix
        double vanillaFood = (percent(liveCurrentFood, liveMaxFood) / 100.0) * 20.0;
        int shownFood = (int) Math.max(0, Math.min(20, vanillaFood));
        if (shownFood != player.getFoodLevel()) {
            player.setFoodLevel(shownFood);
        }

        regenerateHealth(player, liveCurrentHealth, liveMaxHealth);
    }

    private void sendActionBar(Player player, String text) {
        long now = System.currentTimeMillis();
        ActionBar last = actionBars.get(player.getUniqueId());
        if (last != null && last.text().equals(text) && now - last.sentAt() < ACTION_BAR_MILLIS) {
            return;
        }
        actionBars.put(player.getUniqueId(), new ActionBar(text, now));
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(text));
    }

    /** Sets both names when the tag changed or another plugin replaced a name. A list name goes to every player. */
    private void applyNameTag(Player player, String nameTag) {
        Names shown = new Names(nameTag, player.getDisplayName(), player.getPlayerListName());
        if (shown.equals(names.get(player.getUniqueId()))) {
            return;
        }
        player.setDisplayName(nameTag);
        player.setPlayerListName(nameTag);
        names.put(player.getUniqueId(), new Names(nameTag, player.getDisplayName(), player.getPlayerListName()));
    }

    /**
     * Heals 1% of maximum health every five seconds. This is independent of
     * food — food is only the hunger bar now and is never consumed to heal.
     * @param player The player to heal.
     * @param currentHealth The player's current health.
     * @param maxHealth The player's maximum health.
     */
    private void regenerateHealth(Player player, double currentHealth, double maxHealth) {
        long currentTime = System.currentTimeMillis();
        long lastRegen = lastRegenTime.getOrDefault(player.getUniqueId(), 0L);
        if (currentTime - lastRegen < 5000) {
            return;
        }

        if (currentHealth < maxHealth) {
            double newHealth = clamp(currentHealth + maxHealth * 0.01, 0.0, maxHealth);
            provider.updateHealth(player.getUniqueId(), newHealth);
        }
        lastRegenTime.put(player.getUniqueId(), currentTime);
    }

    /**
     * Computes {@code current / max} as a percentage clamped to [0, 100].
     * Returns 0 when the maximum is not positive so the result is never NaN,
     * infinite, negative, or above 100%.
     * @param current The current value.
     * @param max The maximum value.
     * @return The clamped percentage.
     */
    private static double percent(double current, double max) {
        if (max <= 0) {
            return 0.0;
        }
        return clamp((current / max) * 100.0, 0.0, 100.0);
    }

    /**
     * Clamps a value into the inclusive range [min, max].
     * @param value The value to clamp.
     * @param min The lower bound.
     * @param max The upper bound.
     * @return The clamped value.
     */
    private static double clamp(double value, double min, double max) {
        if (max < min) {
            return min;
        }
        return Math.max(min, Math.min(max, value));
    }
}
