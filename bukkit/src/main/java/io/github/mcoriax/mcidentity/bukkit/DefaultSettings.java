package io.github.mcoriax.mcidentity.bukkit;

/** Every setting of this plugin with its default. The database of MCLibs holds what differs. */
public final class DefaultSettings {

    /** YAML with a comment above each setting, which the AI reads. */
    public static final String YAML = """
        license: "free"

        # What every identity owns besides its stats. Both are apart from what the player carries, and MCMultiverse or
        # MCRealm keeps them, so one of the two must be installed.
        # /identity inventory set <true|false> and /identity enderchest set <true|false> change them without a restart.
        identity:
          inventory: false
          enderchest: false

        # Identity storage backend.
        # type: sqlite (default, zero configuration local file), mysql, postgresql,
        # mongodb, or central (the MCIdentity central REST server configured below).
        database:
          type: sqlite
          sqlite:
            # File name inside the plugin data folder
            file: "mcidentity.db"
          mysql:
            host: "localhost"
            port: 3306
            database: "mcidentity"
            username: "root"
            password: "password"
            # false: encrypt when the database offers it. true: always encrypt and check its certificate.
            ssl: false
          postgresql:
            host: "localhost"
            port: 5432
            database: "mcidentity"
            username: "postgres"
            password: "password"
            # false: encrypt when the database offers it. true: always encrypt and check its certificate.
            ssl: false
          mongodb:
            uri: "mongodb://localhost:27017"
            database: "mcidentity"

        # Central server owning all identity data, used when database.type is
        # "central". Every game server on the network points at the same deployment.
        central_server:
          # Base URL of the central server (no trailing slash). It must start with https://,
          # and http:// works only for a server on this machine.
          url: "https://server.com"
          # An API key that the central server issued (mcc_...). It signs every request.
          # Make one for each game server, with the scope for MCIdentity only.
          # The master key of the central server (MCCENTRAL_SERVER_API_KEY) works too.
          token: ""
          # HTTP request timeout in seconds
          timeout_seconds: 10
        """;

    private DefaultSettings() {
    }
}
