# 9.1.0

## Changed

- MCIdentity needs MCLibs 0.15.0 or newer. Update every MCEngine plugin at the same time.
- The AI key and models are set once for every plugin, as settings of MCLibs: `/mclibs settings set MCLibs agents.text <model>`.
- The setting defaults are in the code of the plugin. The jar has no `settings.yml`. Settings you changed are still in the database and still count.

## Removed

- The `agents` settings of MCIdentity. A model or key you set for this plugin no longer counts.
