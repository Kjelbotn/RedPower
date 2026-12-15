# Design and fidelity notes

## Reference scope
Recreate the recognizable systems and gameplay of RedPower 2 across Core, Digital, Mechanical and compatibility concepts. This is an independent implementation, not a binary or source port.

## Engineering constraints
- Server-authoritative inventories, item movement, power, signals and machine state.
- Client receives snapshots/deltas; it never decides machine outcomes.
- Persist durable state in block entities or saved data as appropriate.
- Network topology must survive chunk unload/reload, block removal and server restart.
- Bound machine work; avoid unbounded recursion and full-world scans each tick.
- Deterministic routing and priorities for reproducible multiplayer behavior.
- Version saved data and packets from the beginning.

## Compatibility
- Optional adapters are isolated and never required by the base mod.
- Base mod runs with NeoForge alone.
- Client classes must never load on a dedicated server.

## Provenance
- Implement from independent behavioral specifications and observations.
- Do not copy decompiled code or proprietary original textures, models, sounds or other assets without permission.
- Author new assets with a compatible visual direction.
- Track third-party licenses and attribution.

## Behavioral specification template
For each feature record: inputs/outputs; placement/orientation/connections; tick/update order; inventory/energy/signal semantics; GUI; persistence/synchronization; edge cases/tests; known differences.

## Initial architecture
Package root: `com.kjelbotn.redpower`.
- `RedPowerMod`: mod entry point.
- `registry`: deferred registries.
- `content`: blocks, items, block entities and menus by module.
- `network`: versioned payloads and synchronization.
- `client`: renderers, screens, particles and key bindings.
- `data`: recipes, tags, loot and world generation.
- `gametest`: server-side behavioral tests.

Resource IDs use the `redpower` namespace.