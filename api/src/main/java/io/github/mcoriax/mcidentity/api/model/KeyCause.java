package io.github.mcoriax.mcidentity.api.model;

/** Why an identity key came off a player. */
public enum KeyCause {
    /** The player took it off. */
    COMMAND,
    /** The player died while dropping on death was on. */
    DEATH,
    /** A wear or take off could not be finished, so it was taken back. */
    UNDONE
}
