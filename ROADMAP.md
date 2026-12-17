# Roadmap

## Phase 0 — Foundation
- [ ] NeoForge 1.21.1 / Java 21 Gradle build
- [ ] Mod entrypoint and metadata
- [ ] Common/client separation
- [ ] Deferred registries and conventions
- [ ] Versioned networking
- [ ] GameTest and CI
- [ ] Dedicated-server smoke test
- [ ] License/provenance audit

## Phase 1 — Core
- [ ] Materials and item registry
- [ ] Alloy Furnace recipes, fuel/heat, inventory, GUI and persistence
- [x] Handsaws (durability and crafting remainder)
- [x] Screwdriver for rotating horizontal-facing machines and reversing Sequencer direction
- [ ] Microblocks: placement, selection, collision, lighting and drops (six independently combinable face covers implemented; host-block embedding and mixed materials remain)
- [ ] Multiplayer and save/load tests

## Phase 2 — Digital
- [x] Red Alloy Wire (floor-mounted runs, 0–255 internal signal range, vanilla 0–15 output scaling, one-step attenuation and source-removal regression test)
- [x] Sixteen insulated wire colors with cross-color signal isolation and mixed uninsulated connections
- [x] 0–255 internal signal range with 255-cell attenuation budget
- [ ] Bundled and jacketed cable
- [x] Basic Red Alloy Wire signal propagation and update semantics
- [ ] Network topology, chunk-boundary reconciliation and persistence
- [x] AND, OR, XOR, XNOR, NAND, NOR and NOT gates with directional inputs and outputs
- [x] Toggle Latch with rising-edge detection, persistent output and Mekanism-compatible output
- [x] State Cell with configurable hold interval, sustained output and completion pulse
- [x] RS Latch with persistent Set/Reset state and Reset priority
- [x] Pulse Former with rising-edge detection, two-tick output and Mekanism-compatible signal
- [x] Synchronizer with two remembered inputs, rear lock/reset and two-tick output pulse
- [x] Counter with plus/minus pulse inputs, configurable maximum and step sizes, and positive/negative outputs
- [ ] Compact gate integration and edge-case circuit tests
- [x] Vanilla redstone interoperability for Mekanism machine control (neighbor signal APIs)
- [x] Timer with six intervals, two-tick pulses on three sides and rear stop input
- [x] World-time-synchronised four-output Sequencer with reversible direction
- [x] Sixteen standard and sixteen inverted colored lamps with white light emission
- [ ] Fixture and Cage Lamp variants
- [ ] Rotation, placement, edge-case and chunk-boundary tests

## Phase 3 — Mechanical transport
- [x] Initial Pneumatic Tube network and Transposer item routing through NeoForge inventory capabilities
- [ ] Pneumatic tube item animation and in-flight queue persistence
- [ ] Connection and routing rules
- [ ] Item insertion/extraction/filtering/sorting
- [ ] Transposers, Filters and Sorting Machine behavior
- [ ] Fluid transport where specified
- [ ] Chunk unload/reload and restart recovery

## Phase 4 — Mechanical machines and power
- [ ] Deployers and Block Breakers
- [ ] Frames and Frame Motors
- [ ] Blutricity network and power units
- [ ] Solar/wind generation and batteries
- [ ] Engines and optional compatibility bridges
- [ ] Computer components and programs

## Phase 5 — World and polish
- [ ] Ores, geology and volcano generation
- [ ] Plants and crops
- [ ] Tools, recipes, loot and advancements
- [ ] Original models, blockstates, sounds and textures
- [ ] Tags, data generation and translations

## Phase 6 — Release
- [ ] Client, dedicated-server and multiplayer test matrix
- [ ] Save migration/corruption tests
- [ ] Network performance profiling
- [ ] Modrinth packaging and documentation
- [ ] Release candidate and changelog

## Fidelity policy
For each feature, specify observed legacy behavior and add regression tests. Preserve quirks only when they are demonstrably part of expected gameplay and do not risk data loss, security or severe instability.