package io.github.mcoriax.mcidentity.bukkit.visual;

import io.github.mcoriax.mcidentity.api.display.IdentityDisplay;
import io.github.mcoriax.mcidentity.api.model.IdentitySession;
import org.bukkit.ChatColor;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

/** Writes the action bar and the name tag from the session and what extensions add. */
final class DisplayTexts {

    private static final String PERCENT_FORMAT = "%.0f%%";

    private DisplayTexts() {
    }

    static String actionBar(IdentitySession session, List<IdentityDisplay> displays) {
        UUID player = session.playerUuid();
        List<String> parts = new ArrayList<>();
        displays.forEach(display -> display.actionBar(player).ifPresent(parts::add));
        parts.add(ChatColor.RED + "HP: " + percent(session.currentHealth(), session.stats().getHealth()));
        parts.add(ChatColor.GOLD + "Food: " + percent(session.currentFood(), session.stats().getFood()));
        parts.add(ChatColor.BLUE + "Energy: " + percent(session.currentEnergy(), session.stats().getEnergy()));
        return String.join(ChatColor.GRAY + " | ", parts);
    }

    /** {@return the tagged name, or empty when no extension adds a tag} */
    static Optional<String> nameTag(UUID player, String name, List<IdentityDisplay> displays) {
        String prefixes = displays.stream()
            .flatMap(display -> display.namePrefix(player).stream())
            .collect(Collectors.joining(" "));
        return prefixes.isEmpty() ? Optional.empty() : Optional.of(prefixes + " " + ChatColor.RESET + name);
    }

    /** Clamped to 0 to 100, and 0 for a maximum that is not positive, so it never shows NaN. */
    private static String percent(double current, double max) {
        double ratio = max <= 0 ? 0.0 : Math.max(0.0, Math.min(100.0, current / max * 100.0));
        return String.format(PERCENT_FORMAT, ratio);
    }
}
