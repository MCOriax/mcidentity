---
name: Wiki Sync Rules
description: Which wiki/ page a user-facing MCIdentity change must update in the same pull request.
---

# Wiki Sync Rules

A change to a user-facing surface updates the matching `wiki/` page in the same
pull request.

| Change | Update |
|---|---|
| Commands or permission nodes | `wiki/reference/commands.md` |
| Storage backends or schema | `wiki/reference/database.md` |
| `MCIdentityProvider` or other public API | `wiki/reference/api.md` |
| Custom events | `wiki/reference/bukkit-events.md` |
| MCAgents tools | `wiki/reference/agent-tools.md` |
| EXP actions or profession YAML | `wiki/guides/custom-exp.md` |
| GUI | `wiki/guides/gui.md` |
| Config keys or environment variables | `wiki/environments/env.md` |
| Install steps or platforms | `wiki/environments/installation.md` |
| Modules or build | `wiki/information/architecture.md`, `wiki/information/project-structure.md` |

## Rules

* `README.md` holds only an overview. Detail lives in `wiki/`.
* Environment variables and config examples belong in `wiki/environments/env.md`.
  Do not add a `.env.example`.
* A page added to or removed from `wiki/` updates `wiki/INDEX.md` in the same
  commit.
