package io.github.mcoriax.mcidentity.api.model;

/**
 * A profession as storage holds it: its code and name. {@link ProfessionDefinition}
 * holds everything else, which lives in RAM only.
 */
public interface Profession {
    /**
     * Gets the unique system code.
     * @return The system code.
     */
    String getSystemCode();

    /**
     * Gets the display name.
     * @return The display name.
     */
    String getDisplayName();
}
