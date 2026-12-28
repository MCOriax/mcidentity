package io.github.mcoriax.mcidentity.common;

import io.github.mcengine.mclibs.common.log.LogDraft;
import io.github.mcengine.mclibs.common.log.PluginLog;
import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;
import io.github.mcoriax.mcidentity.api.model.ProfessionProgress;
import io.github.mcoriax.mcidentity.common.model.ProfessionProgressRecord;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.function.LongSupplier;

/** Says what a change of an identity writes to the log. */
final class IdentityLogEntries {

    private final ExpEntries exp;

    IdentityLogEntries(LongSupplier clock) {
        this.exp = new ExpEntries(clock);
    }

    /** Returns the storage with a log entry for every change it is asked for. */
    static IMCIdentityDB record(IMCIdentityDB database, PluginLog log) {
        return log.observe(IMCIdentityDB.class, database, new IdentityLogEntries(System::currentTimeMillis)::describe);
    }

    /** Describes a call of the storage; null when it only reads. */
    LogDraft describe(String method, Object[] arguments, Object answer) {
        return switch (method) {
            case "setActiveProfession" -> LogDraft.activity("profession.changed").player((UUID) arguments[0])
                .with("profession", arguments[1]);
            case "updateProgress" -> progress(LogDraft.audit("progress.set"), arguments, (ProfessionProgress) arguments[2]);
            case "replaceProgress" -> Boolean.TRUE.equals(answer) ? gained(arguments) : null;
            case "updateStats" -> stats((UUID) arguments[0], (PlayerStats) arguments[1]);
            case "addStat" -> LogDraft.audit("stats.changed").player((UUID) arguments[0])
                .with(arguments[1].toString(), arguments[2]);
            case "changeStats" -> changed((UUID) arguments[0], (Map<?, ?>) arguments[1], answer);
            default -> null;
        };
    }

    private LogDraft gained(Object[] arguments) {
        ProfessionProgress before = ((Optional<?>) arguments[2])
            .map(ProfessionProgress.class::cast).orElseGet(ProfessionProgressRecord::starting);
        ProfessionProgress after = (ProfessionProgress) arguments[3];
        if (before.getLevel() != after.getLevel()) {
            return progress(LogDraft.activity("level.changed"), arguments, after).with("before", before.getLevel());
        }
        return exp.start((UUID) arguments[0], (String) arguments[1], before, after)
            .map(start -> progress(LogDraft.activity("exp.changed"), arguments, after)
                .with("before", start.getLevel() + " / " + start.getExp())).orElse(null);
    }

    private static LogDraft progress(LogDraft entry, Object[] arguments, ProfessionProgress now) {
        return entry.player((UUID) arguments[0]).with("profession", arguments[1])
            .with("level", now.getLevel()).with("exp", now.getExp());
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
