---
name: 2026-12-02 Restructure Agent Docs
description: The earlier agent-doc cleanup that removed generic instruction files, replaced INDEX.md files with index routers, corrected stale facts and grouped skills into folders.
tags:
  - agents/history
  - area/agent-docs
date: 2026-12-02
related:
  - "[[2026-12-04-update-agent-docs]]"
---

# 2026-12-02 Restructure Agent Docs

## Summary

Agent files were cleaned up between 2026-12-02 and 2026-12-03 before the rebuild in [[2026-12-04-update-agent-docs]]. Source: the git log of the repository.

## Changes

- `.agents/`: normalized frontmatter on agent files (`docs(agents): normalize frontmatter on agent files`).
- `.agents/`: removed generic instruction files (`docs(agents): remove generic instruction files`).
- `.agents/index/`: replaced `INDEX.md` files with index routers (`docs(agents): replace INDEX.md files with index routers`).
- `.agents/`: corrected stale facts against the code (`docs(agents): correct stale facts against the code`).
- `AGENTS.md`: rewritten as a summary (`docs(agents): rewrite the entry file as a summary`).
- `.agents/skills/`: grouped skills into folders (`docs(agents): group the skills into folders under .agents/skills`, 2026-12-03).

## Agent Docs Updated

- [Maintain Agent Docs](../../../skills/maintain-agent-docs/SKILL.md): describes the layout that replaced this one.
