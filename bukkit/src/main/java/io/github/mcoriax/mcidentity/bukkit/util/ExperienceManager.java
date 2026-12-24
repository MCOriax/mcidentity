package io.github.mcoriax.mcidentity.bukkit.util;

import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;
import io.github.mcoriax.mcidentity.api.model.ProfessionDefinition;
import io.github.mcoriax.mcidentity.api.model.ProfessionProgress;
import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import io.github.mcoriax.mcidentity.bukkit.commands.utils.OpenIdentityGui;
import io.github.mcoriax.mcidentity.common.BaseProfession;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import io.github.mcoriax.mcidentity.common.model.ProfessionProgressRecord;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;

/**
 * Awards the EXP a profession file configures for an action, and levels the
 * worn profession up.
 *
 * <p>An action is configured either with one reward or with a reward per target
 * or per amount range. A reward is a number or a range such as {@code 3~7}.</p>
 */
public class ExperienceManager {

    private final MCIdentityLifecycle lifecycle;

    /**
     * Creates the service.
     * @param lifecycle The services of the running plugin.
     */
    public ExperienceManager(MCIdentityLifecycle lifecycle) {
        this.lifecycle = lifecycle;
    }

    /**
     * Awards EXP for an action with an amount, such as damage dealt.
     * @param player The player.
     * @param action The action key.
     * @param amount The amount, matched against the configured ranges.
     */
    public void awardExp(Player player, String action, double amount) {
        award(player, action, rewards -> rewards.entrySet().stream()
            .filter(entry -> isAmountInRange(amount, entry.getKey()))
            .map(Map.Entry::getValue)
            .findFirst().orElse(null));
    }

    /**
     * Awards EXP for an action with a target, such as the kind of mob killed.
     * @param player The player.
     * @param action The action key.
     * @param targetType The target, matched against the configured targets.
     */
    public void awardExp(Player player, String action, String targetType) {
        award(player, action, rewards -> rewards.get(targetType.toLowerCase()));
    }

    /**
     * Awards EXP for an action without a target. An action configured per target
     * awards nothing here.
     * @param player The player.
     * @param action The action key.
     */
    public void awardExp(Player player, String action) {
        award(player, action, rewards -> null);
    }

    /**
     * Adds EXP to the worn profession, whatever its actions.
     * @param player The player.
     * @param exp The EXP; nothing happens for 0 or less.
     */
    public void awardExp(Player player, int exp) {
        if (exp > 0) {
            lifecycle.provider().getSession(player.getUniqueId())
                .ifPresent(session -> calculateExpAndLevel(player, session, exp));
        }
    }

    /**
     * Looks the reward of an action up in the worn profession and awards it.
     * @param player The player.
     * @param action The action key.
     * @param choice Picks the reward of an action that is configured per target or range; null for none.
     */
    private void award(Player player, String action, Function<Map<String, Object>, Object> choice) {
        ActiveProfessionSession session = lifecycle.provider().getSession(player.getUniqueId()).orElse(null);
        if (session == null) {
            return;
        }
        Object reward = lifecycle.provider().getProfession(session.professionCode()).expActions().get(action);
        if (reward instanceof Map) {
            @SuppressWarnings("unchecked") // ProfessionDefinition keys every reward by string.
            Map<String, Object> rewards = (Map<String, Object>) reward;
            reward = choice.apply(rewards);
        }
        if (reward == null) {
            return;
        }
        int exp = rollReward(reward.toString());
        if (exp > 0) {
            calculateExpAndLevel(player, session, exp);
        }
    }

    /**
     * Checks an amount against a configured range.
     * @param amount The amount.
     * @param rangeKey A range such as {@code 1~10} or {@code 1-10}, or one number.
     * @return True when the range holds the amount; false for a key that is not a range.
     */
    private static boolean isAmountInRange(double amount, String rangeKey) {
        try {
            if (rangeKey.contains("~") || rangeKey.contains("-")) {
                String[] parts = rangeKey.split(rangeKey.contains("~") ? "~" : "-");
                return parts.length == 2
                    && amount >= Double.parseDouble(parts[0].trim())
                    && amount <= Double.parseDouble(parts[1].trim());
            }
            return amount == Double.parseDouble(rangeKey.trim());
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Turns a configured reward into EXP.
     * @param reward A number, or a range such as {@code 3~7} to roll in.
     * @return The EXP, 0 for a reward that is not valid.
     */
    private int rollReward(String reward) {
        try {
            if (!reward.contains("~")) {
                return Integer.parseInt(reward.trim());
            }
            String[] parts = reward.split("~");
            if (parts.length == 2) {
                int min = Integer.parseInt(parts[0].trim());
                int max = Integer.parseInt(parts[1].trim());
                if (min <= max) {
                    return ThreadLocalRandom.current().nextInt(max - min + 1) + min;
                }
            }
        } catch (NumberFormatException e) {
            lifecycle.plugin().getLogger().warning("Invalid EXP configuration value: " + reward);
        }
        return 0;
    }

    /**
     * Adds EXP to the worn profession and handles levelling up.
     *
     * <p>Level and EXP belong to the worn profession; the stat points each level
     * grants go to the player's own stats, so they follow the player whichever
     * profession they wear next.</p>
     * @param player The player.
     * @param session The player's cached session.
     * @param expGained The EXP to add.
     */
    public void calculateExpAndLevel(Player player, ActiveProfessionSession session, int expGained) {
        MCIdentityProvider provider = lifecycle.provider();
        UUID playerUuid = player.getUniqueId();
        String professionCode = session.professionCode();
        ProfessionProgress before = session.progress();
        ProfessionProgressRecord after = advance(before, expGained, provider.getProfession(professionCode));

        provider.updateProgress(playerUuid, professionCode, after);

        int levelsGained = after.level() - before.getLevel();
        if (levelsGained > 0) {
            PlayerStats stats = session.stats();
            PlayerStatsRecord newStats = PlayerStatsRecord.copyOf(stats)
                .withStatPoints(stats.getStatPoints() + levelsGained * BaseProfession.STAT_POINTS_PER_LEVEL);
            provider.updateStats(playerUuid, newStats);
            for (int level = before.getLevel() + 1; level <= after.level(); level++) {
                announceLevelUp(player, professionCode, level);
            }
        }
    }

    /**
     * Adds EXP to a profession's progress. The EXP left at the level cap is dropped.
     * @param progress The current progress.
     * @param expGained The EXP to add.
     * @param profession The profession, for its level cap and the EXP one level costs.
     * @return The new progress.
     */
    private static ProfessionProgressRecord advance(ProfessionProgress progress, int expGained,
                                                    ProfessionDefinition profession) {
        int level = progress.getLevel();
        long exp = (long) progress.getExp() + expGained;
        while (profession.expPerLevel() > 0 && exp >= profession.expPerLevel() && level < profession.maxLevel()) {
            exp -= profession.expPerLevel();
            level++;
        }
        return new ProfessionProgressRecord(level, level >= profession.maxLevel() ? 0 : (int) Math.min(exp, Integer.MAX_VALUE));
    }

    private void announceLevelUp(Player player, String professionCode, int level) {
        lifecycle.scheduler().runForEntity(player, () -> {
            player.sendMessage(ChatColor.GREEN + "Level Up! You are now level " + level + "!");
            OpenIdentityGui.refresh(lifecycle, player);
            lifecycle.provider().changeEffectLevel(player.getUniqueId(), professionCode, level);
        });
    }
}
