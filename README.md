# RedPower Reborn

An independent, clean-room reimplementation of the gameplay and systems of RedPower 2 for Minecraft 1.21.1 on NeoForge.

This project does not include original RedPower 2 source code, assets, or binaries. Third-party code and assets require license review and permission where applicable.

## Target
- Minecraft 1.21.1
- NeoForge 21.1.235
- Java 21
- Dedicated-server compatible

## Current implementation
- NeoForge mod entrypoint and deferred registration foundation.
- RedPower creative tab.
- Initial tin, silver, lead and nikolite material/item registrations.
- Initial ore and resource-block registrations.
- English and Norwegian localization.
- Basic vanilla-smelting and resource-block crafting data.
- Initial loot tables, models, blockstates and mining tags.

**This is an early development build, not a complete or release-ready recreation.** Alloy Furnace, microblocks, wire networks, logic gates, pneumatic tubes, machines, world generation and Blutricity are not implemented yet.

## Principles
- Preserve original gameplay semantics and recognizable behavior wherever independently implementable.
- Prefer fidelity over redesign; document unavoidable differences.
- Keep authoritative logic server-side.
- Persist machine, tube, network, and inventory state safely.
- Do not redistribute unlicensed original assets or code.

## Planned modules
- Core: materials, Alloy Furnace, Handsaws, microblocks and multipart foundations.
- Digital: Red Alloy Wire, insulated/bundled/jacketed cables, logic gates, timers and lamps.
- Mechanical: pneumatic transport, filters, transposers, deployers, breakers, frames, motors, Blutricity, computers and world content.
- Compat: optional integrations with other mods and energy/item APIs.

See [ROADMAP.md](ROADMAP.md), [DESIGN.md](DESIGN.md), and [CONTRIBUTING.md](CONTRIBUTING.md).
