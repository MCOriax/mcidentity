package io.github.mcoriax.mcidentity.bukkit.util;

import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
import org.bukkit.entity.Player;

import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;

/**
 * Awards the EXP a profession file configures for an action, and levels the
 * worn profession up.
 *
 * <p>An action is configured either with one reward or with a reward per target
 * or per amount range. A reward is a number or a range such as {@code 3~7}. Every
 * award is safe on any thread.</p>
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
     * @return True when the player got EXP.
     */
    public boolean awardExp(Player player, String action, double amount) {
        return award(player, action, rewards -> rewards.entrySet().stream()
            .filter(entry -> isAmountInRange(amount, entry.getKey()))
            .map(Map.Entry::getValue)
            .findFirst().orElse(null));
    }

    /**
     * Awards EXP for an action with a target, such as the kind of mob killed.
     * @param player The player.
     * @param action The action key.
     * @param targetType The target, matched against the configured targets.
     * @return True when the player got EXP.
     */
    public boolean awardExp(Player player, String action, String targetType) {
        return award(player, action, rewards -> rewards.get(targetType.toLowerCase()));
    }

    /**
     * Awards EXP for an action without a target. An action configured per target
     * awards nothing here.
     * @param player The player.
     * @param action The action key.
     * @return True when the player got EXP.
     */
    public boolean awardExp(Player player, String action) {
        return award(player, action, rewards -> null);
    }

    /**
     * Adds EXP to the worn profession, whatever its actions.
     * @param player The player.
     * @param exp The EXP; nothing happens for 0 or less.
     */
    public void awardExp(Player player, int exp) {
        if (exp > 0) {
            lifecycle.provider().getSession(player.getUniqueId())
                .ifPresent(session -> lifecycle.provider().addExp(player.getUniqueId(), session.professionCode(), exp));
        }
    }

    /**
     * Looks the reward of an action up in the worn profession and awards it.
     * @param player The player.
     * @param action The action key.
     * @param choice Picks the reward of an action that is configured per target or range; null for none.
     * @return True when the player got EXP.
     */
    private boolean award(Player player, String action, Function<Map<String, Object>, Object> choice) {
        ActiveProfessionSession session = lifecycle.provider().getSession(player.getUniqueId()).orElse(null);
        if (session == null) {
            return false;
        }
        Object reward = lifecycle.provider().getProfession(session.professionCode()).expActions().get(action);
        if (reward instanceof Map) {
            @SuppressWarnings("unchecked") // ProfessionDefinition keys every reward by string.
            Map<String, Object> rewards = (Map<String, Object>) reward;
            reward = choice.apply(rewards);
        }
        if (reward == null) {
            return false;
        }
        int exp = rollReward(reward.toString());
        if (exp <= 0) {
            return false;
        }
        lifecycle.provider().addExp(player.getUniqueId(), session.professionCode(), exp);
        return true;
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
}
