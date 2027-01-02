package io.github.mcoriax.mcidentity.common;

import io.github.mcengine.mclibs.api.agent.AgentAccess;
import io.github.mcengine.mclibs.api.agent.AgentsSettings;
import io.github.mcengine.mclibs.api.agent.Modality;
import io.github.mcengine.mclibs.common.log.PluginLog;
import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Set;
import io.github.mcoriax.mcidentity.common.model.PlayerStatsRecord;
import io.github.mcoriax.mcidentity.api.model.KeyCause;
import io.github.mcoriax.mcidentity.api.display.IdentityDisplay;
import io.github.mcoriax.mcidentity.api.model.IdentitySession;
import io.github.mcoriax.mcidentity.api.model.IdentityStorage;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.UnaryOperator;

/**
 * The whole API of MCIdentity, the identity system. Get it from Bukkit's
 * services manager under this class.
 *
 * <p>Every player has one identity, keyed by their player UUID: stats, health, energy and food, and
 * on request an inventory and an ender chest. Everything else, such as professions, is an extension
 * of its own that builds on this class.</p>
 *
 * <p>Every function may be called on any thread and none blocks, unless its text
 * says something else. A future completes on a storage thread, so go back to the
 * player's thread before you use the server API. When storage fails, MCIdentity
 * logs a warning and the future fails: nothing was read or changed. An online player's data is in RAM, which is called their
 * session. Stat names ignore letter case.</p>
 */
public class MCIdentityProvider {

    /** The backend itself, only to ask which one it is. */
    private final IMCIdentityDB backend;
    private final OrderedPlayerDB database;
    private final IdentityServer server;
    private final SessionCache sessions = new SessionCache();
    private final PlayerCharacters characters;
    private final DisplayRegistry displays = new DisplayRegistry();
    private final AgentAccess agents;
    private final IdentityItems items;
    private final DropOnDeath dropOnDeath;
    private final Set<UUID> loaded = ConcurrentHashMap.newKeySet();

    /**
     * Creates the provider over a storage backend. Only MCIdentity does this.
     * @param database The storage backend.
     * @param server The running server.
     * @param agents The {@code agents} block of the settings.
     */
    public MCIdentityProvider(IMCIdentityDB database, IdentityServer server, AgentAccess agents) {
        this(database, database, server, agents);
    }

    /** The backend itself answers what kind of storage it is; every call goes to {@code database}, which may record it. */
    private MCIdentityProvider(IMCIdentityDB backend, IMCIdentityDB database, IdentityServer server,
                               AgentAccess agents) {
        this.backend = Objects.requireNonNull(backend, "database");
        this.database = new OrderedPlayerDB(database);
        this.server = Objects.requireNonNull(server, "server");
        this.characters = new PlayerCharacters(this.database, sessions);
        this.agents = Objects.requireNonNull(agents, "agents");
        this.items = new IdentityItems(server);
        this.dropOnDeath = new DropOnDeath(this.database);
    }

    /**
     * Creates the provider over the backend named by {@code database.type}. Only MCIdentity does this.
     * @param type The backend type, such as {@code sqlite} or {@code central}.
     * @param options The backend's connection options.
     * @param server The running server.
     * @param agents The {@code agents} block of the settings.
     * @param log Where every change is written.
     * @return The provider.
     * @throws IllegalArgumentException When the type is unknown.
     */
    public static MCIdentityProvider create(String type, Map<String, Object> options, IdentityServer server,
                                            AgentAccess agents, PluginLog log) {
        IMCIdentityDB backend = DatabaseFactory.create(type, options);
        return new MCIdentityProvider(backend, IdentityLogEntries.record(backend, log), server, agents);
    }

    // --- Inventory and ender chest of an identity ---

    /** What a person is told who asks for the items of an identity while nothing keeps them. */
    public static final String ITEMS_PLUGIN_MISSING = "Plugin MCRealm or MCMultiverse isn't installed.";

    /**
     * Reports whether a plugin that keeps the items of identities runs now.
     * @return true when MCMultiverse or MCRealm runs.
     */
    public boolean areItemsAvailable() {
        return server.accountInventories().isPresent();
    }

    /**
     * Reports whether every identity owns an inventory or an ender chest.
     * @param storage Which of the two.
     * @return true when the server switched it on. Both are off at first.
     */
    public boolean isStorageEnabled(IdentityStorage storage) {
        return server.isStorageEnabled(storage);
    }

    /**
     * Switches the inventory or the ender chest of every identity on or off. It counts at once on this
     * server, and after a restart on others that share its settings. No item is deleted.
     * Call it on the server thread.
     * @param storage Which of the two.
     * @param enabled Whether identities have it.
     * @return Completes when it is saved.
     */
    public CompletableFuture<Void> setStorageEnabled(IdentityStorage storage, boolean enabled) {
        return server.setStorageEnabled(storage, enabled);
    }

    /**
     * Shows an online player a page of the inventory or the ender chest of their identity. MCMultiverse
     * or MCRealm keeps the items, apart from those of the player.
     * @param playerUuid The player's UUID.
     * @param storage Which of the two.
     * @param page The page, from 1.
     * @return true when it opened; false when the player was told why not. Fails when it is switched
     *         off, or neither MCMultiverse nor MCRealm runs.
     */
    public CompletableFuture<Boolean> openStorage(UUID playerUuid, IdentityStorage storage, int page) {
        return items.open(playerUuid, storage, page);
    }

    // --- Identity keys ---

    /**
     * Makes a key with the starting stats, which nobody wears yet.
     * @return A future with the new key's UUID.
     */
    public CompletableFuture<UUID> createKey() {
        UUID keyUuid = UUID.randomUUID();
        return database.createKey(keyUuid, PlayerStatsRecord.starting()).thenApply(done -> keyUuid);
    }

    /**
     * @param playerUuid The player's UUID.
     * @return A future with the key the player wears, or empty.
     */
    public CompletableFuture<Optional<UUID>> getWornKey(UUID playerUuid) {
        return database.getWornKey(playerUuid);
    }

    /**
     * Puts a key on an online player. The caller removes the key item once the answer is true.
     * @param playerUuid The player's UUID.
     * @param keyUuid The key's UUID.
     * @param liveValues Puts the health, energy and food the player had left into the new session.
     * @return A future with false when the player wears a key already, or the key is unknown or worn.
     */
    public CompletableFuture<Boolean> wearKey(UUID playerUuid, UUID keyUuid,
                                              UnaryOperator<IdentitySession> liveValues) {
        return characters.wear(playerUuid, keyUuid, liveValues);
    }

    /**
     * Takes the worn key off a player. The caller gives the key item back.
     * @param playerUuid The player's UUID.
     * @param cause Why it came off.
     * @return A future with the key that came off, or empty when the player wore none.
     */
    public CompletableFuture<Optional<UUID>> unwearKey(UUID playerUuid, KeyCause cause) {
        return characters.unwear(playerUuid, cause);
    }

    /**
     * @return Whether a player who dies drops their key, as last read from the storage.
     */
    public boolean isDropOnDeath() {
        return dropOnDeath.isEnabled();
    }

    /**
     * @param enabled Whether a player who dies drops their key.
     * @return A future that completes once it is saved.
     */
    public CompletableFuture<Void> setDropOnDeath(boolean enabled) {
        return dropOnDeath.set(enabled);
    }

    /**
     * Reads the switch again, since another server may have changed it.
     * @return A future that completes once it is read.
     */
    public CompletableFuture<Void> refreshDropOnDeath() {
        return dropOnDeath.refresh();
    }

    /**
     * @param playerUuid The player's UUID.
     * @return Whether MCIdentity has loaded this online player, with or without a key.
     */
    public boolean isLoaded(UUID playerUuid) {
        return loaded.contains(playerUuid);
    }

    // --- Session and stats ---

    /**
     * Reads the stats and live values of an online player, from RAM.
     * @param playerUuid The player's UUID.
     * @return The session, or empty while the player is offline or loading.
     */
    public Optional<IdentitySession> getSession(UUID playerUuid) {
        return sessions.get(playerUuid);
    }

    /**
     * Reads a player's stats and unspent stat points from storage. For an online player {@link #getSession} is faster.
     * @param playerUuid The player's UUID.
     * @return A future with the stats, or empty when the player never joined.
     */
    public CompletableFuture<Optional<PlayerStats>> getStats(UUID playerUuid) {
        return database.getStats(playerUuid);
    }

    /**
     * Overwrites a player's stats and unspent stat points. An online player has them once they are stored.
     * A change made at the same moment is lost, so prefer {@link #changeStats}.
     * @param playerUuid The player's UUID.
     * @param stats The new stats.
     * @return A future that completes once they are stored.
     */
    public CompletableFuture<Void> updateStats(UUID playerUuid, PlayerStats stats) {
        return characters.updateStats(playerUuid, stats);
    }

    /**
     * Adds to one stat of a player. It costs no stat points and fires no event. An unknown stat name changes nothing.
     * @param playerUuid The player's UUID.
     * @param statKey One of {@code energy}, {@code health}, {@code food}, {@code strength}, {@code defense},
     *                {@code wisdom}, {@code luck}, {@code agility} or {@code resilience}.
     * @param amount The amount, below 0 to take away.
     * @return A future that completes once it is stored and in the session of an online player.
     */
    public CompletableFuture<Void> addStat(UUID playerUuid, String statKey, int amount) {
        return characters.addStat(playerUuid, statKey, amount);
    }

    /**
     * Adds to several stats at once, all or nothing, for example to spend stat points. It is safe with
     * several servers on one storage. It fires no event.
     * @param playerUuid The player's UUID.
     * @param changes The amount to add, below 0 to take away, by stat name as in {@link #addStat} or
     *                {@code stat_points}. An unknown name fails the future.
     * @return A future with the stats after the change, or empty when a value would fall below 0 or the
     *         player never joined, and nothing changed.
     */
    public CompletableFuture<Optional<PlayerStats>> changeStats(UUID playerUuid, Map<String, Integer> changes) {
        return characters.changeStats(playerUuid, changes);
    }

    /**
     * Reads one stat of a player from storage.
     * @param playerUuid The player's UUID.
     * @param statKey The stat name, as in {@link #addStat}.
     * @return A future with the value, zero when unknown.
     */
    public CompletableFuture<Integer> getStat(UUID playerUuid, String statKey) {
        return characters.getStat(playerUuid, statKey);
    }

    /**
     * Sets the live health of an online player. Does nothing for others.
     * @param playerUuid The player's UUID.
     * @param health The health, from 0 to the player's health stat.
     */
    public void updateHealth(UUID playerUuid, double health) {
        sessions.update(playerUuid, session -> session.withCurrentHealth(health));
    }

    /**
     * Sets the live energy of an online player. Does nothing for others.
     * @param playerUuid The player's UUID.
     * @param energy The energy, from 0 to the player's energy stat.
     */
    public void updateEnergy(UUID playerUuid, double energy) {
        sessions.update(playerUuid, session -> session.withCurrentEnergy(energy));
    }

    /**
     * Sets the live food of an online player. Does nothing for others.
     * @param playerUuid The player's UUID.
     * @param food The food, from 0 to the player's food stat.
     */
    public void updateFood(UUID playerUuid, double food) {
        sessions.update(playerUuid, session -> session.withCurrentFood(food));
    }

    /**
     * Fills the live health, energy and food of an online player up to their stats.
     * @param playerUuid The player's UUID.
     */
    public void restoreCurrentValues(UUID playerUuid) {
        characters.restoreCurrentValues(playerUuid);
    }

    // --- Called by MCIdentity itself, not by other plugins ---

    /**
     * Reads what an online player wears, and marks them as loaded.
     * @param playerUuid The player's UUID.
     * @param liveValues Puts the health, energy and food the player had left into a fresh session.
     * @return A future with the session, or empty when the player wears no key.
     */
    public CompletableFuture<Optional<IdentitySession>> loadSession(
            UUID playerUuid, UnaryOperator<IdentitySession> liveValues) {
        return characters.loadSession(playerUuid, liveValues).thenApply(session -> {
            loaded.add(playerUuid);
            return session;
        });
    }

    /**
     * Forgets the session at once, for a key that is about to come off. The player stays loaded.
     * @param playerUuid The player's UUID.
     */
    public void dropSession(UUID playerUuid) {
        sessions.remove(playerUuid);
    }

    /**
     * Forgets a player who left.
     * @param playerUuid The player's UUID.
     */
    public void removeSession(UUID playerUuid) {
        loaded.remove(playerUuid);
        sessions.remove(playerUuid);
    }

    /**
     * Creates the storage schema.
     * @return A future that completes once storage is ready, and fails when storage does.
     */
    public CompletableFuture<Void> initializeStorage() {
        return database.initializeSchema();
    }

    /**
     * Reports whether storage is on the central server.
     * @return true for the central backend.
     */
    public boolean isRemoteStorage() {
        return DatabaseFactory.isRemote(backend);
    }

    /**
     * Checks that storage answers.
     * @return A future with true when it does. It never completes exceptionally.
     */
    public CompletableFuture<Boolean> pingStorage() {
        return DatabaseFactory.ping(backend);
    }

    /**
     * Closes storage, when the plugin stops. It may wait for writes that still run.
     */
    public void shutdown() {
        database.shutdown();
    }

    // --- What extensions show ---

    /**
     * Registers what an extension shows on the action bar and before names. Call it from your plugin's
     * {@code onEnable} and unregister it in {@code onDisable}.
     * @param display The display.
     * @return true when it is new.
     */
    public boolean registerDisplay(IdentityDisplay display) {
        return displays.register(display);
    }

    /**
     * Removes a display.
     * @param display The display.
     * @return true when it was registered.
     */
    public boolean unregisterDisplay(IdentityDisplay display) {
        return displays.unregister(display);
    }

    /** {@return the registered displays, in the order they came} */
    public List<IdentityDisplay> getDisplays() {
        return displays.all();
    }

    /**
     * Draws the action bar and the name of an online player now, after an extension changed what it shows.
     * @param playerUuid The player's UUID.
     */
    public void refreshDisplay(UUID playerUuid) {
        server.displayChanged(playerUuid);
    }

    // --- AI agent settings ---

    /**
     * Gets the {@code agents} block of the settings as it is written.
     *
     * @return The settings; {@code global} values are not resolved.
     */
    public AgentsSettings getAgentsSettings() {
        return agents.settings();
    }

    /**
     * Gets the model the agent work of this plugin runs on: {@code agents.text}, or the one of
     * MCAgents when it is {@code global}.
     *
     * @return The model, blank when it is global and MCAgents has none.
     */
    public String getAgentsModel() {
        return agents.model(Modality.TEXT);
    }

    /**
     * Gets the API key the agent work of this plugin spends: {@code agents.token}, or the
     * one of MCAgents when it is {@code global}. Never log or show it.
     *
     * @return The key, blank when it is global and MCAgents has none.
     */
    public String getAgentsToken() {
        return agents.token();
    }
}
