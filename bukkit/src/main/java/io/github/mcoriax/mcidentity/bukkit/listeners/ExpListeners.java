package io.github.mcoriax.mcidentity.bukkit.listeners;

import io.github.mcoriax.mcidentity.bukkit.MCIdentityPlugin;
import io.github.mcoriax.mcidentity.bukkit.util.ExperienceManager;
import org.bukkit.event.Listener;

import java.util.List;

/**
 * The listeners that award profession EXP, one per group of actions.
 */
public final class ExpListeners {

    private ExpListeners() {
    }

    /**
     * Creates the listeners.
     * @param plugin The plugin, with its services started.
     * @return The listeners, in registration order.
     */
    public static List<Listener> create(MCIdentityPlugin plugin) {
        ExperienceManager exp = plugin.experience();
        return List.of(
            new CombatExpListener(plugin),
            new GatheringExpListener(exp),
            new CraftingExpListener(exp),
            new InteractionExpListener(plugin.provider(), exp),
            new MagicAndEconomyExpListener(exp),
            new BuildingAndSurvivalExpListener(plugin),
            new AdvancedExplorationExpListener(exp),
            new SupportExpListener(exp),
            new FarmingAndRanchingExpListener(plugin),
            new ExplorationAndTravelExpListener(exp),
            new InteractionAndArtExpListener(plugin),
            new UtilityAndCombatExpListener(exp),
            new EngineeringExpListener(plugin),
            new DimensionsExpListener(exp),
            new SurvivalExpListener(exp),
            new SpecialEventsExpListener(exp),
            new SpecialtyFarmingExpListener(exp),
            new RanchingAndWildlifeExpListener(exp),
            new WorkstationExpListener(exp),
            new WorldInteractionExpListener(plugin));
    }
}
