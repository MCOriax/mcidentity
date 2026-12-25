package io.github.mcoriax.mcidentity.common;

import java.util.function.UnaryOperator;
import io.github.mcengine.mclibs.api.agent.AgentAccess;
import io.github.mcengine.mclibs.api.agent.AgentsSettings;
import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;
import io.github.mcoriax.mcidentity.api.model.ProfessionProgress;
import org.junit.jupiter.api.BeforeEach;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Logger;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Shared fixtures for {@link MCIdentityProvider} tests.
 * <p>
 * The provider suite is split across focused subclasses (session, query,
 * mutation, state-proxy) to keep each file small; they all
 * share this mocked database and clean RAM state.
 * </p>
 */
abstract class ProviderTestSupport {

    protected IMCIdentityDB mockDatabase;
    protected final IdentityServer server = mock(IdentityServer.class);
    protected MCIdentityProvider provider;
    protected UUID playerId;

    @BeforeEach
    void setUpProvider() {
        mockDatabase = mock(IMCIdentityDB.class);
        provider = new MCIdentityProvider(mockDatabase, server, Logger.getAnonymousLogger(),
            new AgentAccess(new AgentsSettings(null, null), Optional::empty));
        playerId = UUID.randomUUID();
    }

    /** Puts a player online the way a join does. */
    protected void loadSession(String code, ProfessionProgress progress, PlayerStats stats) {
        when(mockDatabase.getActiveProfession(playerId)).thenReturn(CompletableFuture.completedFuture(Optional.of(code)));
        when(mockDatabase.getProgress(playerId, code)).thenReturn(CompletableFuture.completedFuture(Optional.of(progress)));
        when(mockDatabase.getStats(playerId)).thenReturn(CompletableFuture.completedFuture(Optional.of(stats)));
        when(mockDatabase.updateStats(any(), any())).thenReturn(CompletableFuture.completedFuture(null));
        when(mockDatabase.updateProgress(any(), any(), any())).thenReturn(CompletableFuture.completedFuture(null));
        provider.loadSession(playerId, UnaryOperator.identity()).join();
    }
}
