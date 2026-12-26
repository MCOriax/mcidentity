package io.github.mcoriax.mcidentity.api.model;

/**
 * What an identity can own besides its profession. The server switches each on by itself, and both are off at first.
 */
public enum IdentityStorage {

    /** Pages of items of its own, apart from what the player carries. */
    INVENTORY("inventory"),

    /** An ender chest of its own, apart from the one of the player. */
    ENDERCHEST("enderchest");

    private final String key;

    IdentityStorage(String key) {
        this.key = key;
    }

    /** {@return the name in commands and settings} */
    public String key() {
        return key;
    }
}
