---
name: CI Pipeline
description: What the two GitHub Actions workflows in MCIdentity do, and what no workflow checks.
---

# CI Pipeline

`.github/workflows/` holds two workflows. Both call shared workflows in
`MCEngine/actions`.

| Workflow | Trigger | What it does |
|---|---|---|
| `publish.yml` (Publish) | A merged pull request from a `release/{version}` branch into `master`, or `workflow_dispatch` | Publishes `api`, `common` and `bukkit`, then tags `v{version}`. See [GitHub Packages Publishing](../deploy/github-packages-publishing.md). |
| `release.yml` (Release) | A completed Publish run, or `workflow_dispatch` with a tag | Builds `MCIdentity-{version}.jar` from `platforms/engine` and attaches it to the GitHub release for the tag, with `wiki/logs/{Major}/{Minor}/{Patch}/CHANGELOG.md` as the notes. |

## What no workflow checks

No workflow runs on an ordinary push or pull request. Tests and the shading check
run only when you run them, so never cite CI as evidence that a change passed.
Before asking for review, run `./gradlew build`. It runs every test suite and
builds the engine shadow jar, which must carry only its own `plugin.yml`.
