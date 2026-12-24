package io.github.mcoriax.mcidentity.bukkit;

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
 * A real provider over a mocked database, and a way to put a player online.
 */
public final class TestIdentity {

    public final IMCIdentityDB database = mock(IMCIdentityDB.class);
    public final MCIdentityProvider provider =
        new MCIdentityProvider(database, mock(IdentityServer.class), Logger.getAnonymousLogger(),
            new AgentAccess(new AgentsSettings(null, null), Optional::empty));

    public TestIdentity() {
        when(database.updateProgress(any(), anyString(), any())).thenReturn(CompletableFuture.completedFuture(null));
        when(database.updateStats(any(), any())).thenReturn(CompletableFuture.completedFuture(null));
    }

    public void join(UUID playerUuid, String professionCode, int level, int exp, PlayerStats stats) {
        when(database.getActiveProfession(playerUuid)).thenReturn(CompletableFuture.completedFuture(Optional.of(professionCode)));
        when(database.getProgress(playerUuid, professionCode))
            .thenReturn(CompletableFuture.completedFuture(Optional.of(new ProfessionProgressRecord(level, exp))));
        when(database.getStats(playerUuid)).thenReturn(CompletableFuture.completedFuture(Optional.of(stats)));
        provider.loadSession(playerUuid).join();
    }
}
