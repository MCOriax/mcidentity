package io.github.mcoriax.mcidentity.common;

import io.github.mcengine.mclibs.api.agent.AgentAccess;
import io.github.mcengine.mclibs.api.agent.AgentsSettings;
import io.github.mcengine.mclibs.api.agent.Modality;
import io.github.mcengine.mclibs.common.log.PluginLog;
import io.github.mcoriax.mcidentity.api.db.IMCIdentityDB;
import io.github.mcoriax.mcidentity.api.effect.ProfessionEffect;
import io.github.mcoriax.mcidentity.api.model.IdentityStorage;
import io.github.mcoriax.mcidentity.api.model.ActionType;
import io.github.mcoriax.mcidentity.api.model.ActiveProfessionSession;
import io.github.mcoriax.mcidentity.api.model.PlayerStats;
import io.github.mcoriax.mcidentity.api.model.ProfessionDefinition;
import io.github.mcoriax.mcidentity.api.model.ProfessionProgress;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.UnaryOperator;
import java.util.logging.Logger;

/**
 * The whole API of MCIdentity, the profession manager. Get it from Bukkit's
 * services manager under this class.
 *
 * <p>Every player has one character, keyed by their player UUID, and wears one
 * profession at a time. The base profession {@code player} is what a player
 * wears when they wear nothing else.</p>
 *
 * <p>Every function may be called on any thread and none blocks, unless its text
 * says something else. A future completes on a storage thread, so go back to the
 * player's thread before you use the server API. When storage fails, MCIdentity
 * logs a warning and the future fails: nothing was read or changed. An online player's data is in RAM, which is called their
 * session. Profession codes, stat names and
 * effect ids ignore letter case. A null or blank code throws
 * {@link IllegalArgumentException}.</p>
 */
public class MCIdentityProvider {

    /** The backend itself, only to ask which one it is. */
    private final IMCIdentityDB backend;
    private final OrderedPlayerDB database;
    private final Logger logger;
    private final IdentityServer server;
    private final SessionCache sessions = new SessionCache();
    private final PlayerStateStore states = new PlayerStateStore();
    private final ProfessionRegistry professions = new ProfessionRegistry();
    private final ProfessionStorage storage;
    private final PlayerCharacters characters;
    private final ExpLedger exp;
    private final ProfessionEffects effects;
    private final AgentAccess agents;
    private final IdentityItems items;

    /**
     * Creates the provider over a storage backend. Only MCIdentity does this.
     * @param database The storage backend.
     * @param server The running server.
     * @param logger Where a failing or unknown effect is reported.
     * @param agents The {@code agents} block of the settings.
     */
    public MCIdentityProvider(IMCIdentityDB database, IdentityServer server, Logger logger,
                             AgentAccess agents) {
        this(database, database, server, logger, agents);
    }

    /** The backend itself answers what kind of storage it is; every call goes to {@code database}, which may record it. */
    private MCIdentityProvider(IMCIdentityDB backend, IMCIdentityDB database, IdentityServer server, Logger logger,
                               AgentAccess agents) {
        this.backend = Objects.requireNonNull(backend, "database");
        this.database = new OrderedPlayerDB(database);
        this.logger = Objects.requireNonNull(logger, "logger");
        this.server = Objects.requireNonNull(server, "server");
        this.storage = new ProfessionStorage(this.database, professions);
        this.characters = new PlayerCharacters(this.database, sessions, server);
        this.exp = new ExpLedger(this.database, sessions, professions, server);
        this.effects = new ProfessionEffects(professions, logger);
        this.agents = Objects.requireNonNull(agents, "agents");
        this.items = new IdentityItems(server);
    }

    /**
     * Creates the provider over the backend named by {@code database.type}. Only MCIdentity does this.
     * @param type The backend type, such as {@code sqlite} or {@code central}.
     * @param options The backend's connection options.
     * @param server The running server.
     * @param logger Where a failing or unknown effect is reported.
     * @param agents The {@code agents} block of the settings.
     * @param log Where every change is written.
     * @return The provider.
     * @throws IllegalArgumentException When the type is unknown.
     */
    public static MCIdentityProvider create(String type, Map<String, Object> options, IdentityServer server, Logger logger,
                                            AgentAccess agents, PluginLog log) {
        IMCIdentityDB backend = DatabaseFactory.create(type, options);
        return new MCIdentityProvider(backend, IdentityLogEntries.record(backend, log), server, logger, agents);
    }

    // --- Inventory and ender chest of an identity ---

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

    // --- Professions ---

    /**
     * Registers a profession. Call it from your plugin's {@code onEnable}:
     * MCIdentity stores the registered professions on the first tick.
     * @param profession The profession.
     * @return true when it is registered; false when a profession with this code already exists. That
     *         one is kept, so a profession in the settings of MCIdentity wins.
     */
    public boolean registerProfession(ProfessionDefinition profession) {
        return professions.register(profession);
    }

    /**
     * Registers professions as they are written in the settings of MCIdentity. Call it from
     * your plugin's {@code onEnable}, on the server thread. A code that already exists is kept
     * and logged, and so is a profession that cannot be read.
     * @param professions The content of each profession by its key, such as the values of a
     *                    {@code ConfigurationSection}. The key is the code when it names none.
     */
    public void registerProfessions(Map<String, ?> professions) {
        server.registerProfessions(professions);
    }

    /**
     * Reads a profession from RAM.
     * @param professionCode The profession's code.
     * @return The profession. An unknown code gives one with the default values; check it with {@link #hasProfession}.
     */
    public ProfessionDefinition getProfession(String professionCode) {
        return professions.get(professionCode);
    }

    /**
     * Reports whether a profession is registered.
     * @param professionCode The profession's code.
     * @return true when it is.
     */
    public boolean hasProfession(String professionCode) {
        return professions.contains(professionCode);
    }

    /**
     * Lists the registered professions from RAM.
     * @return The base profession first, then the others by code. The list cannot be changed.
     */
    public List<ProfessionDefinition> getProfessions() {
        return professions.all();
    }

    // --- The worn profession ---

    /**
     * Reads the profession an online player wears, from RAM.
     * @param playerUuid The player's UUID.
     * @return The profession's code ({@code player} when none), or empty while the player is offline or loading.
     */
    public Optional<String> getActiveProfession(UUID playerUuid) {
        return sessions.get(playerUuid).map(ActiveProfessionSession::professionCode);
    }

    /**
     * Reads the profession a player wears from storage, online or not.
     * @param playerUuid The player's UUID.
     * @return A future with the code, or empty when none was ever stored.
     */
    public CompletableFuture<Optional<String>> loadActiveProfession(UUID playerUuid) {
        return database.getActiveProfession(playerUuid);
    }

    /**
     * Stores the profession a player wears. An online player sees it at once and its effects start.
     * This checks no permission and no cooldown and fires no event, and it accepts a code that is
     * not registered: check it with {@link #hasProfession}.
     * @param playerUuid The player's UUID.
     * @param professionCode The profession's code.
     * @return A future that completes once the change is stored.
     */
    public CompletableFuture<Void> setActiveProfession(UUID playerUuid, String professionCode) {
        return characters.setActiveProfession(playerUuid, professionCode);
    }

    /**
     * Puts a player back in the base profession, the way {@link #setActiveProfession} does.
     * @param playerUuid The player's UUID.
     * @return A future that completes once the change is stored.
     */
    public CompletableFuture<Void> clearActiveProfession(UUID playerUuid) {
        return characters.setActiveProfession(playerUuid, BaseProfession.CODE);
    }

    /**
     * Writes an entry in the profession log.
     * @param playerUuid The player's UUID.
     * @param professionCode The profession put on or taken off.
     * @param actionType What happened.
     * @return A future that completes once the entry is stored.
     */
    public CompletableFuture<Void> logAction(UUID playerUuid, String professionCode, ActionType actionType) {
        return characters.logAction(playerUuid, professionCode, actionType);
    }

    // --- Session, progress and stats ---

    /**
     * Reads what an online player wears, its progress, their stats and their live values, from RAM.
     * @param playerUuid The player's UUID.
     * @return The session, or empty while the player is offline or loading.
     */
    public Optional<ActiveProfessionSession> getSession(UUID playerUuid) {
        return sessions.get(playerUuid);
    }

    /**
     * Reads how far a player has levelled one profession, from storage.
     * @param playerUuid The player's UUID.
     * @param professionCode The profession's code.
     * @return A future with the progress, or empty when the player never gained any in it.
     */
    public CompletableFuture<Optional<ProfessionProgress>> getProgress(UUID playerUuid, String professionCode) {
        return characters.getProgress(playerUuid, professionCode);
    }

    /**
     * Overwrites how far a player has levelled one profession. An online player who wears it sees
     * the new value once it is stored. It gives no stat points and no level message; {@link #awardExp(UUID, int)} does.
     * @param playerUuid The player's UUID.
     * @param professionCode The profession's code.
     * @param progress The new progress.
     * @return A future that completes once it is stored.
     */
    public CompletableFuture<Void> updateProgress(UUID playerUuid, String professionCode, ProfessionProgress progress) {
        return characters.updateProgress(playerUuid, professionCode, progress);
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

    // --- EXP ---

    /**
     * Awards the EXP the worn profession gives for an action, which may be an
     * action of your own. Nothing happens when the player is offline, or when
     * their profession does not name the action or rewards it per target. The
     * award runs a moment later on the player's thread and handles level ups.
     * @param playerUuid The player's UUID.
     * @param action The action key as the profession names it.
     */
    public void awardExp(UUID playerUuid, String action) {
        server.awardExp(playerUuid, action);
    }

    /**
     * Awards the EXP the worn profession gives for an action on a target, the
     * way {@link #awardExp(UUID, String)} does. An action with one reward gives it for every target.
     * @param playerUuid The player's UUID.
     * @param action The action key as the profession names it.
     * @param targetType The target, such as {@code zombie}. Letter case does not count.
     */
    public void awardExp(UUID playerUuid, String action, String targetType) {
        server.awardExp(playerUuid, action, targetType);
    }

    /**
     * Adds EXP to the profession an online player wears, whatever its actions. The award runs a
     * moment later on the player's thread and handles level ups.
     * @param playerUuid The player's UUID.
     * @param exp The EXP; nothing happens for 0 or less.
     */
    public void awardExp(UUID playerUuid, int exp) {
        server.awardExp(playerUuid, exp);
    }

    // --- Effects ---

    /**
     * Registers an effect that professions can name by its id. Call it from your
     * plugin's {@code onEnable}. The order does not matter: a profession may name
     * an effect that is registered later.
     * @param effect The effect.
     * @return true when it is registered; false when an effect with this id already exists, which is kept.
     */
    public boolean registerEffect(ProfessionEffect effect) {
        return effects.register(effect);
    }

    // --- Changing profession ---

    /**
     * Checks whether a player must wait before changing profession again.
     * @param playerUuid The player's UUID.
     * @return true while the cooldown runs.
     */
    public boolean isOnSwapCooldown(UUID playerUuid) {
        return states.isOnSwapCooldown(playerUuid);
    }

    /**
     * Starts a player's swap cooldown.
     * @param playerUuid The player's UUID.
     */
    public void setSwapCooldown(UUID playerUuid) {
        states.setSwapCooldown(playerUuid);
    }

    /**
     * Ends a player's swap cooldown.
     * @param playerUuid The player's UUID.
     */
    public void clearSwapCooldown(UUID playerUuid) {
        states.clearSwapCooldown(playerUuid);
    }

    /**
     * Reads the time left on a player's swap cooldown.
     * @param playerUuid The player's UUID.
     * @return The milliseconds, zero when none.
     */
    public long getRemainingSwapCooldownMillis(UUID playerUuid) {
        return states.getRemainingSwapCooldownMillis(playerUuid);
    }

    /**
     * Writes a duration as minutes and seconds.
     * @param millis The duration.
     * @return The text, such as {@code 2m 5s}.
     */
    public String formatTime(long millis) {
        return PlayerStateStore.formatTime(millis);
    }

    // --- Called by MCIdentity itself, not by other plugins ---

    /**
     * Sets how long players wait between profession changes.
     * @param minutes The minutes; zero or less turns the cooldown off.
     */
    public void setSwapCooldownMinutes(int minutes) {
        states.setSwapCooldownMinutes(minutes);
    }

    /**
     * Reports whether a player has a profession change in progress.
     * @param playerUuid The player's UUID.
     * @return true while one is in progress.
     */
    public boolean isEquipPending(UUID playerUuid) {
        return states.isEquipPending(playerUuid);
    }

    /**
     * Marks whether a player has a profession change in progress.
     * @param playerUuid The player's UUID.
     * @param pending true when one starts, false when it ends.
     */
    public void setEquipPending(UUID playerUuid, boolean pending) {
        states.setEquipPending(playerUuid, pending);
    }

    /**
     * Creates a player's stats row when there is none yet.
     * @param playerUuid The player's UUID.
     * @param stats The starting stats.
     * @return A future that completes once the row exists, and fails when storage does.
     */
    public CompletableFuture<Void> createPlayer(UUID playerUuid, PlayerStats stats) {
        return database.createPlayer(playerUuid, stats);
    }

    /**
     * Loads a player's session into RAM when they join, and starts the effects of
     * the profession they wear. {@link #createPlayer} comes first.
     * @param playerUuid The player's UUID.
     * @param liveValues Sets what the player has left of health, energy and food in a session where all are full.
     * @return A future with the session, or empty when the player has no stats row.
     */
    public CompletableFuture<Optional<ActiveProfessionSession>> loadSession(
            UUID playerUuid, UnaryOperator<ActiveProfessionSession> liveValues) {
        return characters.loadSession(playerUuid, liveValues);
    }

    /**
     * Adds EXP to one profession of a player, online or not, and handles level ups. EXP that cannot be
     * stored is kept for {@link #retryExp}.
     * @param playerUuid The player's UUID.
     * @param professionCode The profession's code.
     * @param exp The EXP, above 0.
     * @return A future that completes once it is stored.
     */
    public CompletableFuture<Void> addExp(UUID playerUuid, String professionCode, int exp) {
        return this.exp.add(playerUuid, professionCode, exp);
    }

    /** Tries again to store the EXP that a storage failure left behind. */
    public void retryExp() {
        exp.retry();
    }

    /**
     * Drops a player's session when they quit.
     * @param playerUuid The player's UUID.
     */
    public void removeSession(UUID playerUuid) {
        sessions.remove(playerUuid);
    }

    /**
     * Starts the effects of the worn profession, after stopping what runs. Call it on the player's thread.
     * @param playerUuid The player's UUID.
     */
    public void startEffects(UUID playerUuid) {
        sessions.get(playerUuid).ifPresent(effects::start);
    }

    /**
     * Tells the running effects about a new level. Call it on the player's thread.
     * @param playerUuid The player's UUID.
     * @param professionCode The profession that levelled up.
     * @param level The new level.
     */
    public void changeEffectLevel(UUID playerUuid, String professionCode, int level) {
        effects.changeLevel(playerUuid, professionCode, level);
    }

    /**
     * Stops the effects of a player. Call it on the player's thread.
     * @param playerUuid The player's UUID.
     */
    public void stopEffects(UUID playerUuid) {
        effects.stop(playerUuid);
    }

    /**
     * Stops the effects of every player, when the plugin stops.
     */
    public void stopAllEffects() {
        effects.stopAll();
    }

    /**
     * Creates or migrates the storage schema and stores the registered professions.
     * @return A future that completes once storage is ready, and fails when storage does.
     */
    public CompletableFuture<Void> initializeStorage() {
        return storage.initialize();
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
        exp.retry();
        database.shutdown();
        long players = exp.unstored();
        if (players > 0) {
            logger.warning("The latest EXP of " + players + " players could not be stored and is lost.");
        }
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
