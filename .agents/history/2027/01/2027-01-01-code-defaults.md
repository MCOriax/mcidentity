---
name: Setting Defaults in Code
description: settings.yml became DefaultSettings for MCLibs 0.15.0, version 9.1.0.
tags:
  - agents/history
date: 2027-01-01
---

# Setting Defaults in Code

- `bukkit` `DefaultSettings.YAML` replaces `resources/settings.yml`; `PluginSettings.load(plugin, DefaultSettings.YAML)` reads it.
- MCLibs 0.15.0. The AI key and models are settings of MCLibs, so this plugin has no `agents` block.
- Version 9.1.0.
