package io.github.mcoriax.mcidentity.common;

import io.github.mcengine.mclibs.common.log.LogDraft;
import io.github.mcengine.mclibs.common.log.PluginLog;
import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** Says what a change of an identity writes to the log. */
final class IdentityLogEntries {

    static IMCIdentityDB record(IMCIdentityDB database, PluginLog log) {
        return log.observe(IMCIdentityDB.class, database, new IdentityLogEntries()::describe);
    }

    /** Describes a call of the storage; null when it only reads. */
    LogDraft describe(String method, Object[] arguments, Object answer) {
        return switch (method) {
            case "createKey" -> LogDraft.audit("key.created").with("key", arguments[0]);
            case "wearKey" -> LogDraft.activity("key.worn").player((UUID) arguments[0]).with("key", arguments[1])
                .with("result", Boolean.FALSE.equals(answer) ? "refused" : null);
            case "unwearKey" -> answer instanceof Optional<?> key && key.isPresent()
                ? LogDraft.activity("key.unworn").player((UUID) arguments[0]).with("key", key.get())
                    .with("cause", arguments[1].toString().toLowerCase(Locale.ROOT))
                : null;
            case "setDropOnDeath" -> LogDraft.audit("drop_on_death.set").with("enabled", arguments[0]);
            case "updateStats" -> stats((UUID) arguments[0], (PlayerStats) arguments[1]);
            case "addStat" -> LogDraft.audit("stats.changed").player((UUID) arguments[0])
                .with(arguments[1].toString(), arguments[2]);
            case "changeStats" -> changed((UUID) arguments[0], (Map<?, ?>) arguments[1], answer);
            default -> null;
        };
    }

    private static LogDraft stats(UUID player, PlayerStats now) {
        return LogDraft.audit("stats.set").player(player).with("stat_points", now.getStatPoints())
            .with("health", now.getHealth()).with("food", now.getFood()).with("energy", now.getEnergy())
            .with("strength", now.getStrength()).with("defense", now.getDefense()).with("wisdom", now.getWisdom())
            .with("luck", now.getLuck()).with("agility", now.getAgility()).with("resilience", now.getResilience());
    }

    private static LogDraft changed(UUID player, Map<?, ?> changes, Object answer) {
        LogDraft entry = LogDraft.activity("stats.changed").player(player);
        changes.forEach((stat, amount) -> entry.with(stat.toString(), amount));
        return entry.with("result", answer instanceof Optional<?> now && now.isEmpty() ? "refused" : null);
    }
}
