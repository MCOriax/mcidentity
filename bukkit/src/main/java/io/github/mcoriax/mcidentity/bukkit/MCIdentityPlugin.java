package io.github.mcoriax.mcidentity.bukkit;

import io.github.mcengine.mclibs.api.agent.AgentsSettings;
import io.github.mcengine.mclibs.api.agent.Modality;
import io.github.mcengine.mclibs.bukkit.agent.AgentServices;
import io.github.mcengine.mclibs.bukkit.agent.AgentsConfig;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformSchedulers;
import io.github.mcoriax.mcidentity.bukkit.bridge.mcagents.BukkitIdentityToolPort;
import io.github.mcoriax.mcidentity.bukkit.commands.MCIdentityCommand;
import io.github.mcoriax.mcidentity.bukkit.config.DatabaseOptions;
import io.github.mcoriax.mcidentity.bukkit.listeners.ExpListeners;
import io.github.mcoriax.mcidentity.bukkit.listeners.MCIdentityListener;
import io.github.mcoriax.mcidentity.bukkit.listeners.PlayerLoginListener;
import io.github.mcoriax.mcidentity.bukkit.listeners.PlayerRespawnListener;
import io.github.mcoriax.mcidentity.bukkit.listeners.ProfessionNameTagListener;
import io.github.mcoriax.mcidentity.bukkit.listeners.StatsListener;
import io.github.mcoriax.mcidentity.bukkit.storage.StorageRetry;
import io.github.mcoriax.mcidentity.bukkit.tabcompleter.MCIdentityTabCompleter;
import io.github.mcoriax.mcidentity.bukkit.util.ExperienceManager;
import io.github.mcoriax.mcidentity.bukkit.util.PassiveExpService;
import io.github.mcoriax.mcidentity.bukkit.visual.IdentityVisuals;
import io.github.mcoriax.mcidentity.common.BaseProfession;
import io.github.mcoriax.mcidentity.common.MCIdentityManager;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import io.github.mcoriax.mcidentity.tools.MyIdentityStatsTool;
import io.github.mcoriax.mcidentity.tools.MyIdentityTool;
import org.bukkit.command.PluginCommand;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

/**
 * The plugin on every server: it owns the start and stop order and holds the
 * services the commands and listeners use.
 */
public class MCIdentityPlugin extends JavaPlugin {

    private PlatformScheduler scheduler;
    private StorageRetry storage;
    private ExperienceManager experience;
    private PassiveExpService passiveExp;
    private IdentityVisuals visuals;
    private FileConfiguration textures;

    /** The {@code agents} block of config.yml, all {@code global} until enabled. */
    private volatile AgentsSettings agentsSettings = new AgentsSettings(null, null);

    @Override
    public void onEnable() {
        // A disabled plugin writes config.yml, which holds the switch, and nothing else.
        saveDefaultConfig();
        if (!getConfig().getBoolean("enable", false)) {
            getLogger().warning("Plugin is disabled in config.yml. No data files were generated. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        scheduler = PlatformSchedulers.create(this);
        textures = loadTextures();
        ProfessionConfigLoader.registerBaseProfession();
        loadOwnProfessions();
        logLicense(getConfig().getString("license", "free"));
        agentsSettings = AgentsConfig.read(getConfig());
        getLogger().info("AI agent model: " + (agentsSettings.globalModel(Modality.TEXT)
            ? "global (MCAgents)" : agentsSettings.model(Modality.TEXT)));
        MCIdentityManager.setProfessionSwapCooldownMinutes(getConfig().getInt("profession_swap_cooldown", 0));

        if (!startStorage()) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        experience = new ExperienceManager(this);
        passiveExp = new PassiveExpService(this);
        passiveExp.start();
        visuals = new IdentityVisuals(scheduler);
        visuals.start();
        registerCommand();
        registerListeners();
        BukkitIdentityToolPort port = new BukkitIdentityToolPort(this);
        AgentServices.register(this, List.of(new MyIdentityTool(port), new MyIdentityStatsTool(port)));

        getLogger().info("MCIdentityPlugin has been enabled!");
    }

    @Override
    public void onDisable() {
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
        if (MCIdentityProvider.hasDatabase()) {
            MCIdentityProvider.instance.shutdown();
        }
        getLogger().info("MCIdentityPlugin has been disabled!");
    }

    /**
     * Starts the backend named by {@code database.type}. The professions are
     * registered in it once it answers.
     * @return False when the backend cannot be created from the configuration.
     */
    private boolean startStorage() {
        String type = getConfig().getString("database.type", "sqlite");
        MCIdentityProvider provider;
        try {
            provider = MCIdentityProvider.create(type,
                DatabaseOptions.read(getConfig(), getDataFolder(), type, "mcidentity.db"));
        } catch (IllegalArgumentException e) {
            getLogger().severe(e.getMessage() + " (supported: sqlite, mysql, postgresql, mongodb, central). Disabling...");
            return false;
        }
        storage = new StorageRetry(scheduler, getLogger(), type, "registered professions",
            () -> provider.initializeStorage().thenCompose(v -> registerProfessions(provider)));
        // A central server may still be starting: players wait until their data can be read.
        if (provider.isRemoteStorage()) {
            register(new PlayerLoginListener(this, storage::isInitialized));
        }
        // The first tick runs after every plugin is enabled, so the add-ons' professions are stored too.
        scheduler.runGlobalLater(() -> {
            if (MCIdentityManager.getRegisteredProfessions().size() == 1) {
                getLogger().warning("No professions are configured. Add files to the professions folder, or install "
                    + "an add-on such as MCIdentityProfessionExamples.");
            }
            storage.start();
        }, 1L);
        return true;
    }

    private void loadOwnProfessions() {
        File folder = new File(getDataFolder(), "professions");
        folder.mkdirs();
        new ProfessionConfigLoader(getLogger()).load(folder, Set.of(BaseProfession.CODE));
    }

    /**
     * Registers the professions of an add-on. Call it from the add-on's
     * {@code onEnable}: MCIdentity stores the registered professions on the
     * first tick. A profession that already exists is kept, so the files in
     * MCIdentity's own {@code professions} folder win.
     * @param folder The folder with one YAML file per profession.
     */
    public void registerProfessions(File folder) {
        new ProfessionConfigLoader(getLogger()).load(folder, Set.copyOf(MCIdentityManager.getRegisteredProfessions().keySet()));
    }

    private static CompletableFuture<Void> registerProfessions(MCIdentityProvider provider) {
        CompletableFuture<Void> chain = CompletableFuture.completedFuture(null);
        for (Map.Entry<String, String> entry : MCIdentityManager.getRegisteredProfessions().entrySet()) {
            chain = chain.thenCompose(v -> provider.createProfession(entry.getKey(), entry.getValue()));
        }
        return chain;
    }

    private void registerCommand() {
        PluginCommand command = getCommand("identity");
        command.setExecutor(new MCIdentityCommand(this));
        command.setTabCompleter(new MCIdentityTabCompleter());
    }

    private void registerListeners() {
        register(new MCIdentityListener(this));
        register(new StatsListener(experience));
        register(new PlayerRespawnListener(this));
        register(new ProfessionNameTagListener(this));
        ExpListeners.create(this).forEach(this::register);
    }

    private void register(Listener listener) {
        getServer().getPluginManager().registerEvents(listener, this);
    }

    private void logLicense(String license) {
        if (license.equalsIgnoreCase("free")) {
            getLogger().info("Running with free license. Some features may be limited.");
        } else if (license.equalsIgnoreCase("premium")) {
            getLogger().info("Running with premium license. All features enabled!");
        } else {
            getLogger().warning("Unknown license type in config.yml. Defaulting to free license.");
        }
    }

    private FileConfiguration loadTextures() {
        File file = new File(getDataFolder(), "textures.yml");
        if (!file.exists()) {
            saveResource("textures.yml", false);
        }
        return YamlConfiguration.loadConfiguration(file);
    }

    /** {@return the scheduler that runs work on the right thread of this server} */
    public PlatformScheduler scheduler() {
        return scheduler;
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

    /** {@return whether the storage schema exists and the professions are registered in it} */
    public boolean isStorageInitialized() {
        return storage != null && storage.isInitialized();
    }

    /** {@return the {@code agents} block as written in config.yml} */
    public AgentsSettings getAgentsSettings() {
        return agentsSettings;
    }

    /** {@return the model this plugin's agent work runs on, blank when it is global and MCAgents has none} */
    public String getAgentsModel() {
        return agentsSettings.resolveModel(Modality.TEXT, AgentServices.find(this));
    }

    /** {@return the API key this plugin's agent work spends, blank when it is global and MCAgents has none} */
    public String getAgentsToken() {
        return agentsSettings.resolveToken(AgentServices.find(this));
    }
}
