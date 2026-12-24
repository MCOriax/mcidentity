---
name: maintain-agent-docs
description: How the agent docs of the MCIdentity repository are organized and how to keep them current after every task. Use at the end of any task that changes the repository.
metadata:
  tags: agents/skill area/agent-docs
  related: "decisions-index history-index project-status"
  updated: "2026-12-24"
---

# Maintain Agent Docs

Keep `AGENTS.md` and `.agents/**` accurate whenever the repository changes.

## When to Use

- At the start of a task, to find the docs for the area you will change.
- At the end of every task that changed anything in the repository.

## Prerequisites

- Audience: `AGENTS.md` and `.agents/**` are written for AI agents. Human documentation is `README.md` and `wiki/`; do not copy it here, reference it by path.
- Scope: these docs describe only this repository. Other repositories (the add-ons, MCAgents, the central server) appear only as contract-level integrations in plain text, with no links into them.

## Folder Map

| Path | Content |
|------|---------|
| `AGENTS.md` | Entry file: summary and index only. |
| `.agents/architecture/` | Repository map, rules, module isolation, safe degradation. |
| `.agents/build/` | Gradle wiring, Java toolchain, engine jar export. |
| `.agents/ci/` | GitHub Actions workflows. |
| `.agents/storage/` | Storage facade, schema, SQL safety. |
| `.agents/central/` | Central server REST contract. |
| `.agents/professions/` | Character data model and RAM session cache. |
| `.agents/threading/` | Folia threading and async policy. |
| `.agents/security/` | Secret handling. |
| `.agents/wiki/` | Which `wiki/` pages a change must update. |
| `.agents/skills/{skill-name}/SKILL.md` | Procedures for changing this repository, one folder per skill. |
| `skills/{skill-id}/SKILL.md` | Skills for people who use the plugin. The documentation website publishes every file of this folder, so it holds the public contract only and nothing internal. |
| `.agents/state/` | `project-status.md`, `open-work.md`, `known-issues.md`. |
| `.agents/history/{YYYY}/{MM}/` | Append-only change records. |
| `.agents/decisions/` | `{NNNN}-{slug}.md` plus `decisions-index.md`. |

## Conventions

- File names are lowercase kebab-case and unique across all of `.agents/`.
- History entries are `{YYYY-MM-DD}-{slug}.md`. Decision records are `{NNNN}-{slug}.md`.
- Inside `.agents/`, link with wikilinks by file name, for example `[[storage-abstraction]]`. In `AGENTS.md`, use relative Markdown links. Quote wikilinks in YAML.
- Every file starts with frontmatter: `name`, `description`, then optional `tags`, `related`, `source-paths`, `updated` (`date` and `status` for history and decisions). Each file has exactly one type tag: `agents/entry`, `agents/overview`, `agents/domain`, `agents/skill`, `agents/state`, `agents/history` or `agents/decision`.
- Every command in a skill must exist in the repository.
- A skill stands alone and does one job. A reader who has only that `SKILL.md` can follow it: write the needed facts into it, and use links only as optional background. Split a skill that does two jobs. Only `skills/profession-configure/` has more files, and it needs nothing outside its folder.
- In `skills/`, `{skill-id}` is `mcidentity-{verb}-{noun}`, there are no links, and every Java example compiles against the version it names.

## Steps

1. Read `AGENTS.md`, then [[project-status]], [[open-work]] and [[known-issues]].
2. Read the docs and skills for the area you change. Find them from `AGENTS.md` or by searching `source-paths`.
3. While working, update each doc that your change makes inaccurate, and `source-paths` when paths move.
   - A function of `MCIdentityProvider`, a model, an event or a permission changed: change the file in `skills/` that shows it in the same commit. `grep -rl '{name}' skills` finds it.
   - The format of a profession file changed: change `skills/profession-configure/`. `ProfessionSkillTest` loads its examples.
4. After a finished change, write `.agents/history/{YYYY}/{MM}/{YYYY-MM-DD}-{slug}.md` and add it to the top of [[history-index]].
5. Update [[project-status]] (snapshot, health, Last Change). Remove finished items from [[open-work]] and fixed items from [[known-issues]].
6. Record a significant technical choice as a new decision and add it to [[decisions-index]].
7. When you add, rename or delete an `.agents/` file, update `AGENTS.md` and every link to it.
8. Set `updated` on every file you changed or re-verified, using `date +%F`.

## Verification

```bash
find .agents -name '*.md' -not -name SKILL.md -exec basename {} \; | sort | uniq -d
for f in AGENTS.md $(find .agents -name '*.md' -not -path '.agents/plans/*'); do head -n1 "$f" | grep -qx -- '---' || echo "$f"; done
```

- Both commands print nothing. Every wikilink target must exist as `.agents/**/{target}.md`.

## Related

- [[decisions-index|Decisions Index]]
- [[history-index|History Index]]
