package io.github.mcoriax.mcidentity.bukkit;

import io.github.mcengine.mclibs.api.agent.AgentAccess;
import io.github.mcengine.mclibs.api.agent.Modality;
import io.github.mcengine.mclibs.bukkit.agent.AgentCommands;
import io.github.mcengine.mclibs.bukkit.agent.AgentServices;
import io.github.mcengine.mclibs.bukkit.agent.AgentsConfig;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformSchedulers;
import io.github.mcengine.mclibs.bukkit.settings.PluginSettings;
import io.github.mcengine.mclibs.bukkit.version.PluginVersions;
import io.github.mcoriax.mcidentity.bukkit.bridge.mcagents.BukkitIdentityToolPort;
import io.github.mcoriax.mcidentity.bukkit.commands.MCIdentityCommand;
import io.github.mcoriax.mcidentity.bukkit.config.DatabaseOptions;
import io.github.mcoriax.mcidentity.bukkit.listeners.ExpListeners;
import io.github.mcoriax.mcidentity.bukkit.listeners.MCIdentityListener;
import io.github.mcoriax.mcidentity.bukkit.listeners.PlacedBlockListener;
import io.github.mcoriax.mcidentity.bukkit.listeners.PlayerLoginListener;
import io.github.mcoriax.mcidentity.bukkit.listeners.PlayerRespawnListener;
import io.github.mcoriax.mcidentity.bukkit.listeners.ProfessionNameTagListener;
import io.github.mcoriax.mcidentity.bukkit.listeners.StatsListener;
import io.github.mcoriax.mcidentity.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentity.bukkit.storage.StorageRetry;
import io.github.mcoriax.mcidentity.bukkit.tabcompleter.MCIdentityTabCompleter;
import io.github.mcoriax.mcidentity.bukkit.util.ExperienceManager;
import io.github.mcoriax.mcidentity.bukkit.util.LiveValues;
import io.github.mcoriax.mcidentity.bukkit.util.PassiveExpService;
import io.github.mcoriax.mcidentity.bukkit.visual.IdentityVisuals;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import io.github.mcoriax.mcidentity.tools.MyIdentityStatsTool;
import io.github.mcoriax.mcidentity.tools.MyIdentityTool;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.List;

/**
 * The plugin on every server: it owns the start and stop order and holds the
 * services the commands and listeners use.
 */
public final class MCIdentityLifecycle {

    private final JavaPlugin plugin;

    private PlatformScheduler scheduler;
    private MCIdentityProvider provider;
    private StorageRetry storage;
    private ExperienceManager experience;
    private PassiveExpService passiveExp;
    private IdentityVisuals visuals;
    private FileConfiguration textures;

    /**
     * @param plugin The plugin this starts and stops.
     */
    MCIdentityLifecycle(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    /** Starts the plugin. */
    void start() {
        PluginSettings.load(plugin);

        scheduler = PlatformSchedulers.create(plugin);
        textures = loadTextures();
        logLicense(plugin.getConfig().getString("license", "free"));
        AgentAccess agents = AgentsConfig.access(plugin);
        plugin.getLogger().info("AI agent model: " + (agents.settings().globalModel(Modality.TEXT)
            ? "global (MCAgents)" : agents.settings().model(Modality.TEXT)));

        if (!startStorage(agents)) {
            plugin.getServer().getPluginManager().disablePlugin(plugin);
            return;
        }
        provider.setSwapCooldownMinutes(plugin.getConfig().getInt("profession_swap_cooldown", 0));
        loadOwnProfessions();
        experience = new ExperienceManager(this);
        passiveExp = new PassiveExpService(this);
        passiveExp.start();
        visuals = new IdentityVisuals(provider, scheduler);
        visuals.start();
        registerCommand();
        registerListeners();
        BukkitIdentityToolPort port = new BukkitIdentityToolPort(plugin, provider);
        AgentServices.register(plugin, List.of(new MyIdentityTool(port), new MyIdentityStatsTool(port)));
        // Last, so an add-on that depends on MCIdentity finds it ready.
        plugin.getServer().getServicesManager().register(MCIdentityProvider.class, provider, plugin, ServicePriority.Normal);

        plugin.getLogger().info("MCIdentityPlugin has been enabled!");
    }

    /** Stops the plugin, also after a refused or failed start. */
    void stop() {
        plugin.getServer().getServicesManager().unregisterAll(plugin);
        if (storage != null) {
            storage.stop();
        }
        // The buffered EXP needs the storage that closes below.
        if (passiveExp != null) {
            passiveExp.stop();
        }
        if (visuals != null) {
            visuals.stop();
        }
        if (provider != null) {
            for (Player player : plugin.getServer().getOnlinePlayers()) {
                provider.getSession(player.getUniqueId()).ifPresent(session -> LiveValues.save(player, session));
            }
            provider.stopAllEffects();
            provider.shutdown();
        }
        plugin.getLogger().info("MCIdentityPlugin has been disabled!");
    }

    /**
     * Creates the provider over the backend named by {@code database.type}. The
     * professions are stored in it once it answers.
     * @param agents What the agent work of this plugin runs on.
     * @return False when the backend cannot be created from the configuration.
     */
    private boolean startStorage(AgentAccess agents) {
        String type = plugin.getConfig().getString("database.type", "sqlite");
        try {
            provider = MCIdentityProvider.create(type,
                DatabaseOptions.read(plugin.getConfig(), plugin.getDataFolder(), type, "mcidentity.db"),
                new BukkitIdentityServer(this), plugin.getLogger(), agents);
        } catch (IllegalArgumentException e) {
            plugin.getLogger().severe(e.getMessage() + " Disabling...");
            return false;
        }
        storage = new StorageRetry(scheduler, plugin.getLogger(), type, "registered professions",
            provider::initializeStorage);
        // A central server may still be starting: players wait until their data can be read.
        if (provider.isRemoteStorage()) {
            register(new PlayerLoginListener(plugin, provider, storage::isInitialized));
        }
        // The first tick runs after every plugin is enabled, so the add-ons' professions are stored too.
        scheduler.runGlobalLater(() -> {
            if (provider.getProfessions().size() == 1) {
                plugin.getLogger().warning("No professions are configured. Add files to the professions folder, or install "
                    + "an add-on such as MCIdentityProfessionExamples.");
            }
            storage.start();
        }, 1L);
        return true;
    }

    private void loadOwnProfessions() {
        File folder = new File(plugin.getDataFolder(), "professions");
        folder.mkdirs();
        provider.registerProfessions(folder);
    }

    private void registerCommand() {
        PluginCommand command = plugin.getCommand("identity");
        command.setExecutor(new MCIdentityCommand(this));
        command.setTabCompleter(new MCIdentityTabCompleter(provider));
        PluginVersions.enable(plugin, "identity", Permissions.VERSION);
        AgentCommands.enable(plugin, "identity", "mcoriax.mcidentity.command");
    }

    private void registerListeners() {
        register(new MCIdentityListener(this));
        register(new StatsListener(provider, experience));
        register(new PlacedBlockListener());
        register(new PlayerRespawnListener(this));
        register(new ProfessionNameTagListener(this));
        ExpListeners.create(this).forEach(this::register);
    }

    private void register(Listener listener) {
        plugin.getServer().getPluginManager().registerEvents(listener, plugin);
    }

    private void logLicense(String license) {
        if (license.equalsIgnoreCase("free")) {
            plugin.getLogger().info("Running with free license. Some features may be limited.");
        } else if (license.equalsIgnoreCase("premium")) {
            plugin.getLogger().info("Running with premium license. All features enabled!");
        } else {
            plugin.getLogger().warning("Unknown license type in the settings. Defaulting to free license.");
        }
    }

    private FileConfiguration loadTextures() {
        File file = new File(plugin.getDataFolder(), "textures.yml");
        if (!file.exists()) {
            plugin.saveResource("textures.yml", false);
        }
        return YamlConfiguration.loadConfiguration(file);
    }

    /** {@return the plugin as the server knows it, for its logger, its keys and its listeners} */
    public JavaPlugin plugin() {
        return plugin;
    }

    /** {@return the scheduler that runs work on the right thread of this server} */
    public PlatformScheduler scheduler() {
        return scheduler;
    }

    /** {@return the provider, for MCIdentity's own classes; other plugins take it from the services manager} */
    public MCIdentityProvider provider() {
        return provider;
    }

    /** {@return the service that awards profession EXP} */
    public ExperienceManager experience() {
        return experience;
    }

    /** {@return the service that awards playtime EXP} */
    public PassiveExpService passiveExp() {
        return passiveExp;
    }

    /** {@return the service that draws the action bar, the name tag and the health and food bars} */
    public IdentityVisuals visuals() {
        return visuals;
    }

    /** {@return the content of textures.yml} */
    public FileConfiguration textures() {
        return textures;
    }
}
