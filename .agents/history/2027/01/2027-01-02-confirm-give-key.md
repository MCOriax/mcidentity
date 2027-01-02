---
name: Confirm a Given Key
description: Release 10.0.1, giving an identity key by AI asks for a confirmation.
tags:
  - agents/history
date: 2027-01-02
---

# Confirm a Given Key

- `GiveIdentityKeyTool` returns true from `needsConfirmation()`, as every tool that makes an item does. MCAgents 10.4.1 runs such a call only once per request.
