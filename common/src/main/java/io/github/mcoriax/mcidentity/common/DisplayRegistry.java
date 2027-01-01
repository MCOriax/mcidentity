package io.github.mcoriax.mcidentity.common;

import io.github.mcoriax.mcidentity.api.display.IdentityDisplay;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/** The displays extensions registered, in the order they came. */
final class DisplayRegistry {

    private final List<IdentityDisplay> displays = new CopyOnWriteArrayList<>();

    boolean register(IdentityDisplay display) {
        return ((CopyOnWriteArrayList<IdentityDisplay>) displays).addIfAbsent(Objects.requireNonNull(display, "display"));
    }

    boolean unregister(IdentityDisplay display) {
        return displays.remove(display);
    }

    List<IdentityDisplay> all() {
        return List.copyOf(displays);
    }
}
