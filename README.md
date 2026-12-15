# RedPower Reborn

An independent, clean-room reimplementation of the gameplay systems of RedPower 2 for Minecraft 1.21.1 on NeoForge.

This is a community project and is not affiliated with or endorsed by the original RedPower author. It does not include original RedPower 2 source code, binaries, textures, models, sounds or other assets. No decompilation or reverse-engineering of the original mod is used. Any third-party code or assets require an explicit license/provenance review.

## Target
- Minecraft 1.21.1
- NeoForge 21.1.x
- Java 21
- Dedicated-server compatible

## Implemented foundation
- NeoForge entry point and deferred registration foundation.
- RedPower creative tab.
- Initial Core material, ore, storage-block and decorative-block registrations.
- English and Norwegian localization.
- Basic vanilla smelting and storage-block crafting data.
- Basic block models, blockstates, loot tables and mining tags.

**Status: early development. Not a complete or release-ready recreation.** Alloy Furnace, microblocks, wires, logic gates, pneumatic tubes, machine behavior, energy networks, world generation, plants and computers are still outstanding.

## Fidelity approach
- Reproduce documented original behavior where it can be independently specified.
- Prefer original interaction and recipe semantics over redesign.
- Maintain regression tests for signal propagation, item routing, machine processing and world persistence.
- Document every adaptation made for modern Minecraft.
- Custom, original assets will replace the temporary vanilla-texture placeholders before release.

## Planned modules
- Core: materials, Alloy Furnace, Handsaws, microblocks and multipart foundations.
- Digital: Red Alloy Wire, insulated/bundled/jacketed cables, logic gates, timers and lamps.
- Mechanical: pneumatic transport, filters, transposers, deployers, breakers, frames, motors, Blutricity and computers.
- Compat: optional integrations with other mods and item/energy APIs.

See [ROADMAP.md](ROADMAP.md), [DESIGN.md](DESIGN.md), and [CONTRIBUTING.md](CONTRIBUTING.md).
