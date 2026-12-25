package io.github.mcoriax.mcidentity.bukkit;

import java.util.function.UnaryOperator;
import java.util.Map;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import io.github.mcoriax.mcidentity.api.model.ProfessionProgress;
import io.github.mcengine.mclibs.api.agent.AgentAccess;
import io.github.mcengine.mclibs.api.agent.AgentsSettings;
import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;
import io.github.mcoriax.mcidentity.common.IdentityServer;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import io.github.mcoriax.mcidentity.common.model.ProfessionProgressRecord;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * A real provider over a mocked database that keeps the progress and stats of one player, and a way to put a player online.
 */
public final class TestIdentity {

    public final IMCIdentityDB database = mock(IMCIdentityDB.class);
    public final MCIdentityProvider provider =
        new MCIdentityProvider(database, mock(IdentityServer.class), Logger.getAnonymousLogger(),
            new AgentAccess(new AgentsSettings(null, null), Optional::empty));

    private ProfessionProgress progress;
    private PlayerStats stats;

    public TestIdentity() {
        when(database.getProgress(any(), anyString()))
            .thenAnswer(call -> CompletableFuture.completedFuture(Optional.ofNullable(progress)));
        when(database.replaceProgress(any(), anyString(), any(), any())).thenAnswer(call -> {
            progress = call.getArgument(3);
            return CompletableFuture.completedFuture(true);
        });
        when(database.changeStats(any(), any())).thenAnswer(call -> {
            Map<String, Integer> changes = call.getArgument(1);
            stats = new PlayerStatsRecord(stats.getStatPoints() + changes.getOrDefault("stat_points", 0),
                stats.getEnergy(), stats.getHealth(), stats.getFood(),
                stats.getStrength() + changes.getOrDefault("strength", 0), stats.getDefense(),
                stats.getWisdom(), stats.getLuck(), stats.getAgility(), stats.getResilience());
            return CompletableFuture.completedFuture(Optional.of(stats));
        });
    }

    public void join(UUID playerUuid, String professionCode, int level, int exp, PlayerStats stats) {
        when(database.getActiveProfession(playerUuid)).thenReturn(CompletableFuture.completedFuture(Optional.of(professionCode)));
        this.progress = new ProfessionProgressRecord(level, exp);
        this.stats = stats;
        when(database.getStats(playerUuid)).thenReturn(CompletableFuture.completedFuture(Optional.of(stats)));
        provider.loadSession(playerUuid, UnaryOperator.identity()).join();
    }
}
