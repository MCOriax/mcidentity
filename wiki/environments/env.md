# Environment Variables

[← Back to README](../../README.md)

The plugin itself is configured at runtime through its settings,
not through environment variables — see [Installation & Setup](installation.md)
and [Data Storage](../reference/database.md) for those settings. Environment variables come
into play in two places: **building and publishing** the library modules to
GitHub Packages, and **consuming** those packages from another project. This
page documents both.

> All example values below are placeholders. Replace them with your own
> credentials and never commit real tokens.

**Contents**

1. [Publishing to GitHub Packages](#1-publishing-to-github-packages)
2. [Consuming the published packages](#2-consuming-the-published-packages)
3. [Runtime configuration](#3-runtime-configuration)

---

## 1. Publishing to GitHub Packages

The `api`, `common`, and `bukkit` modules publish to the GitHub Packages Maven
registry for `MCOriax/mcidentity`. The Gradle publishing block reads two
environment variables:

| Variable | Required | Description |
|---|---|---|
| `GITHUB_ACTOR` | yes | The GitHub username (or CI actor) performing the publish. |
| `GITHUB_TOKEN` | yes | A token with the `write:packages` scope. In GitHub Actions the automatically provided `GITHUB_TOKEN` is used. |

```bash
export GITHUB_ACTOR=your_github_username
export GITHUB_TOKEN=your_github_token

./gradlew publish
```

In a GitHub Actions workflow these are supplied automatically:

```yaml
env:
  GITHUB_ACTOR: ${{ github.actor }}
  GITHUB_TOKEN: ${{ secrets.GITHUB_TOKEN }}
```

### Automatic releases

You normally do not publish by hand. `.github/workflows/publish.yml` runs when
a `release/{version}` pull request merges and reads `project-version` from `gradle.properties`:

* If the tag `v{version}` (for example `v4.7.0`) already exists, it stops and
  publishes nothing — an ordinary merge is a no-op.
* If the tag does not exist, it runs `./gradlew build`, publishes the `api`,
  `common`, and `bukkit` modules with `./gradlew publish`, and then creates and
  pushes the tag `v{version}` on that commit.

The tag is created after the publish, so a failed publish never leaves a tag
behind. The run can be repeated from the **Actions** tab with *Run workflow*.
The version must be `Major.Minor.Patch`; anything else fails the run.

When that run succeeds, `.github/workflows/release.yml` builds
`MCIdentity-{version}.jar` from the tagged commit and attaches it to a GitHub
release for `v{version}`, using `wiki/logs/{Major}/{Minor}/{Patch}/CHANGELOG.md`
as the notes.

Both files only call the shared workflows in
[MCEngine/actions](https://github.com/MCEngine/actions), which hold the steps
for every plugin in the family.

---

## 2. Consuming the published packages

GitHub Packages **always requires authentication**, even to read. A consuming
project supplies a GitHub username and a Personal Access Token (classic) with
the `read:packages` scope. Provide them as environment variables:

| Variable | Required | Description |
|---|---|---|
| `GITHUB_ACTOR` | yes | The GitHub username reading the packages. |
| `GITHUB_TOKEN` | yes | A Personal Access Token with the `read:packages` scope. |

```bash
export GITHUB_ACTOR=your_github_username
export GITHUB_TOKEN=your_github_token
```

The consumer's Gradle repository then reads them:

```groovy
repositories {
    maven {
        url = "https://maven.pkg.github.com/MCOriax/mcidentity"
        credentials {
            username = System.getenv("GITHUB_ACTOR")
            password = System.getenv("GITHUB_TOKEN")
        }
    }
}
```

See [Developer API Usage](../reference/api.md) for the full integration guide.

---

## 3. Runtime configuration

The plugin has no runtime environment variables.

MCIdentity has no `config.yml`. MCLibs keeps the settings of every plugin in one database, and all servers that
share this database have the same settings. Without any setup, MCIdentity runs on the defaults below.

There are two ways to change a setting:

* **Ask the AI:** `/identity chat` or `/identity ask <text>`, such as "let players change their profession every 10 minutes". This needs MCAgents and
  MCAgentsChat, and the node `mcoriax.mcidentity.command.settings`, which operators have. The AI never gets a password, token or key:
  you type it in the chat when you are asked, and it goes straight into the database, encrypted.
* **By command:** `/mclibs settings set MCIdentity <setting> <value>`, in the game or in the console, for operators. `/mclibs settings get
  MCIdentity` shows every setting. A password, token or key is set with `/mclibs settings secret MCIdentity <setting>`: you type it
  after the command, when you are asked.

A change counts after a restart. [Settings of every plugin](https://github.com/MCEngine/mclibs/blob/master/wiki/guides/settings.md)
explains how servers share settings, the key file, and settings of one server only.

When MCLibs uses a shared database that MCIdentity supports, MCIdentity keeps its data there too. Set `database.type` only when MCIdentity should use
another one.

The main settings are:

- **Storage backend** — `database.type` and its per backend connection section
  (`sqlite`, `mysql`, `postgresql`, `mongodb`). See [Data Storage](../reference/database.md).
- **Central server** — when `database.type: central`, the `central_server`
  section holds the deployment URL, bearer token, and timeout:

  ```yaml
  database:
    type: central
  central_server:
    url: "https://server.com"
    token: "mcc_..." # an API key that the central server issued
    timeout_seconds: 10
  ```

  The `token` is an API key that the central server
  ([`server-axum`](https://github.com/MCEngine/server-axum)) issued. Make one for each
  game server, with the scope for MCIdentity only: the plugin signs every request with it.
  The master key (`MCCENTRAL_SERVER_API_KEY`) works too. The `url` must start with
  `https://`; `http://` works only for a central server on the same machine.
- **Profession swap cooldown** — `profession_swap_cooldown`, in minutes (default `0`,
  no cooldown), the wait between two profession changes.
- **AI agent** — `agents.token` and a model per modality, all `global` by default. See
  [AI agent model and key](#ai-agent-model-and-key) below.

### AI agent model and key

The `agents` block chooses the AI model and the API key MCIdentity's agent
work runs on:

```yaml
agents:
  token: global
  text: global
  image: global
  video: global
  speech: global
  decisions: global
  embeddings: global
  rerank: global
  transcription: global
  audio: global
```

The nine modality keys (`text`, `image`, `video`, `speech`, `decisions`, `embeddings`,
`rerank`, `transcription`, `audio`) ship as `global`. Each is read on its own:
`global` resolves the same key from MCAgents, and any other value is a model of OpenRouter, or `{provider}:{model}` for another provider of MCAgents.

- **`global`** (the shipped value of every key) means "whatever MCAgents is configured
  with". The value is read at runtime settings of MCAgents, so the whole server shares one key and one model per
  modality, and a change in MCAgents applies without a change here. It needs
  MCAgents 9.0.0 or newer.
- **Any other value** is used as written: a model such as `openrouter/free`, or `{provider}:{model}` for another provider of MCAgents, for a modality, or an API key for
  `token`. Use this to run MCIdentity on its own model or key while the rest of the
  server shares MCAgents'.
- **Fallback.** A missing or blank value counts as `global`. Without MCAgents a
  `global` value resolves blank.

Other plugins read the resolved text model and key from `MCIdentityProvider#getAgentsModel()`
and `#getAgentsToken()`; `#getAgentsSettings()` returns the block as configured. On
enable the plugin logs `AI agent model: global (MCAgents)` or the explicit model. The
key is never logged.
