package io.github.mcoriax.mcidentity.bukkit;

import org.bukkit.plugin.java.JavaPlugin;

/**
 * The class the server loads. It only hands the server's calls to {@link MCIdentityLifecycle};
 * the API of the plugin is {@code MCIdentityProvider}.
 */
public final class MCIdentityPlugin extends JavaPlugin {

    private MCIdentityLifecycle lifecycle;

    @Override
    public void onEnable() {
        lifecycle = new MCIdentityLifecycle(this);
        lifecycle.start();
    }

    @Override
    public void onDisable() {
        lifecycle.stop();
    }
}
