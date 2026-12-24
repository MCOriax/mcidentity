package io.github.mcoriax.mcidentity.bukkit.listeners;

import io.github.mcoriax.mcidentity.bukkit.MCIdentityLifecycle;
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
     * @param lifecycle The services of the running plugin.
     * @return The listeners, in registration order.
     */
    public static List<Listener> create(MCIdentityLifecycle lifecycle) {
        ExperienceManager exp = lifecycle.experience();
        return List.of(
            new CombatExpListener(lifecycle),
            new GatheringExpListener(exp),
            new CraftingExpListener(exp),
            new InteractionExpListener(lifecycle.provider(), exp),
            new MagicAndEconomyExpListener(exp),
            new BuildingAndSurvivalExpListener(lifecycle),
            new AdvancedExplorationExpListener(exp),
            new SupportExpListener(exp),
            new FarmingAndRanchingExpListener(lifecycle),
            new ExplorationAndTravelExpListener(exp),
            new InteractionAndArtExpListener(lifecycle),
            new UtilityAndCombatExpListener(exp),
            new EngineeringExpListener(lifecycle),
            new DimensionsExpListener(exp),
            new SurvivalExpListener(exp),
            new SpecialEventsExpListener(exp),
            new SpecialtyFarmingExpListener(exp),
            new RanchingAndWildlifeExpListener(exp),
            new WorkstationExpListener(exp),
            new WorldInteractionExpListener(lifecycle));
    }
}
