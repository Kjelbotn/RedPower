# RedPower Reborn

An independent, clean-room reimplementation of the gameplay systems of RedPower 2 for Minecraft 1.21.1 on NeoForge.

This is a community project and is not affiliated with or endorsed by the original RedPower author. It does not include original RedPower 2 source code, binaries, textures, models, sounds or other assets. No decompilation or reverse-engineering of the original mod is used. Any third-party code or assets require an explicit license/provenance review.

## Target
- Minecraft 1.21.1
- NeoForge 21.1.x
- Java 21
- Dedicated-server compatible

## Implemented so far
- NeoForge entry point, deferred registries and a pinned Gradle/Java 21 CI build.
- RedPower creative tab.
- Initial Core material, ore, storage-block and decorative-block registrations.
- English and Norwegian localization and base data resources.
- Alloy Furnace block, oriented placement, block entity, persistent 11-slot inventory, sided inventory access, menu and initial client GUI.
- Fuel-powered server-side processing with nine unordered ingredient slots and output capacity checks.
- Datapack-driven shapeless recipes for Brass, Red Alloy and Blue Alloy. Alloy recipes are deliberately isolated under the `redpower:alloy/` recipe ID path so unrelated vanilla crafting recipes cannot run in the machine.
- Alloy Furnace crafting recipe: eight bricks in a ring.
- Durable Handsaw with one durability consumed per crafting cut and a breakable crafting remainder.
- Reusable Screwdriver that rotates horizontal-facing machines and logic gates in place; sneak-use rotates counter-clockwise.
- First placeable stone microblock cover: six face orientations, one-eighth-block collision geometry, face-count-aware drops and a Handsaw recipe producing eight covers.
- Red Alloy Wire: floor-mounted connections, server-authoritative 0–255 internal signal strength, vanilla/Mekanism output scaled to 0–15, and a maximum 255-cell range from full power.
- Sixteen insulated Red Alloy Wire colors: matching colors connect, uninsulated wire can connect to every color, and different insulated colors remain isolated.
- Seven directional digital gates (AND, OR, XOR, XNOR, NAND, NOR, NOT) with server-side input evaluation and front-facing signal output.
- Toggle Latch: persistent rising-edge toggle with a rear input, front output and Mekanism-compatible signal delivery.
- State Cell: sustained primary output while the input is high, configurable delayed release and a two-tick completion pulse on a separate output.
- RS Latch: persistent Set/Reset memory with a defined Reset priority and a Mekanism-compatible front output.
- Pulse Former: one two-tick pulse on each rising input edge, with re-arming only after the input returns low.
- Synchronizer: remembers independent left/right input events, pulses when both have arrived and supports a rear Lock/Reset input.
- Counter: configurable positive/negative pulse counter with independent increment/decrement steps and separate limit outputs.
- Pneumatic Tube network: six-way tube connections, bounded loaded-chunk-safe routing and a redstone-pulse-activated Transposer that extracts one item stack from an adjacent inventory, skips full destinations and inserts into the next reachable inventory endpoint. The Alloy Furnace also exposes a sided NeoForge `IItemHandler` capability.
- Adjustable RedPower Timer with six saved interval presets, two-tick pulses on three sides and a rear redstone stop input.
- World-time-synchronised four-output Sequencer with adjustable step interval, clockwise/counter-clockwise direction and a single active redstone output.
- Sixteen standard and sixteen inverted RedPower lamps using Lumar, each with white level-15 block light while illuminated.
- Native Mekanism redstone-control compatibility: RedPower wires, gates, Timer and Sequencer expose vanilla neighbor signals used by Mekanism machines, verified against the hasNeighborSignal and getBestNeighborSignal semantics without a mandatory Mekanism dependency.

**Status: early development. Not a complete or release-ready recreation.** The Alloy Furnace has dedicated-server GameTests for registration and brass processing. The first Handsaw and one-eighth-thick stone-cover system are implemented with GameTest coverage. Six face covers can coexist in one microblock cell with combined collision geometry and each occupied face is returned when the cell is broken. Red Alloy Wire supports floor-mounted horizontal runs, 0–255 internal signal strength, vanilla 0–15 output scaling and uninsulated-to-insulated connections. Sixteen insulated colors connect to the uninsulated wire and to matching colors, while different insulated colors remain isolated; bundled cables, side-mounted routing, chunk-edge topology reconciliation, arbitrary host-block embedding, mixed microblock materials, precise microblock selection and microblock lighting behavior remain outstanding. Current textures and GUI panel are temporary vanilla/primitive placeholders, not final original artwork.

## Fidelity approach
- Reproduce documented original behavior where it can be independently specified.
- Prefer original interaction and recipe semantics over redesign.
- Maintain regression tests for signal propagation, item routing, machine processing and world persistence.
- Document every adaptation made for modern Minecraft.
- Create original textures, models, sounds and GUI artwork before release.

## Planned modules
- Core: materials, Alloy Furnace, Handsaws, microblocks and multipart foundations.
- Digital: Red Alloy Wire, insulated/bundled/jacketed cables, logic gates, timers, sequencers and lamps.
- Mechanical: pneumatic transport, filters, transposers, deployers, breakers, frames, motors, Blutricity and computers.
- Compat: optional integrations with other mods and item/energy APIs.

See [ROADMAP.md](ROADMAP.md), [DESIGN.md](DESIGN.md), and [CONTRIBUTING.md](CONTRIBUTING.md).


## Mekanism redstone compatibility

RedPower uses Minecraft's native redstone signal contract rather than depending on Mekanism classes. Mekanism 1.21.x machine tiles sample `Level.hasNeighborSignal(machinePos)` and apply their configured `RedstoneControl` mode. Red Alloy Wire, logic gates, Toggle Latch, RS Latch, State Cell, Pulse Former, Synchronizer, Timer and Sequencer expose their output through the vanilla signal APIs, and dedicated GameTests exercise the same neighbor-signal queries and 0–15 signal strengths. This means the compatibility remains available without Mekanism installed and does not require a special cable or adapter.

To control a Mekanism machine, place a RedPower signal source next to it and set the machine's redstone-control mode in its GUI. `HIGH` runs while powered, `LOW` runs while unpowered, and `PULSE` reacts to a rising edge. `DISABLED` ignores redstone control.