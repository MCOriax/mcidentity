---
name: Open Work
description: Work that is in progress or planned for this repository, with the evidence for each item.
tags:
  - agents/state
updated: 2026-12-04
---

# Open Work

## In Progress

- No code work is in progress. No `TODO`, `FIXME`, `HACK` or `XXX` marker exists in the Java, Gradle or workflow files.

## Planned

- [ ] Fill in the license: `LICENSE` contains only the heading `# License`, evidence: `LICENSE`.
- [ ] Remove `MCIdentityManager.createDatabase` once no caller remains: it is `@Deprecated` and delegates to `DatabaseFactory.create`, evidence: `common/src/main/java/io/github/mcoriax/mcidentity/common/MCIdentityManager.java`.
- [ ] Share the remaining add-on code through the core (`MCIdentityBridge`, the Folia scheduler, an abstract plugin base): recorded as deferred, evidence: [[2026-10-11-phase-2-findings]].
