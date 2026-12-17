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
 
## Red Alloy Wire — initial behavior
- Wire cells are floor-mounted and connect visually to same-level horizontal Red Alloy Wire neighbors.
- Each wire cell stores an 8-bit 0–255 power value in block state. Vanilla redstone input is scaled by 17 per level; output is converted back to 0–15 for vanilla/Mekanism consumers. Internal power loses one level per connected wire cell, allowing up to 255 cells from a full-strength source.
- Power loses one level across each neighboring wire cell, and wire output is available to vanilla redstone consumers.
- Removing a source must eventually clear the entire downstream run; regression coverage exercises a three-cell line.
- Sixteen insulated colors now isolate their signals from different colors. Bundled/jacketed cables, side-mounted wire, chunk-edge topology reconciliation and network-wide optimized propagation remain outstanding.

 
## Insulated Red Alloy Wire
- Sixteen dye-color variants are available as individual placeable blocks and crafting results.
- Insulated wires connect to another insulated wire of the same color or to uninsulated Red Alloy Wire. Uninsulated wire connects to all insulated colors. Different insulated colors do not pass signal between one another, even when physically adjacent.
- Same-color wires retain the base Red Alloy Wire power rules and attenuation.
- The initial colored-wire models use vanilla wool textures as temporary color placeholders; custom RedPower cable textures remain planned.

 
## Digital logic gates — initial behavior
- AND, OR, XOR, XNOR, NAND, NOR and NOT are directional floor-mounted gate blocks.
- The left and right sides are input faces; output is emitted only toward the facing direction.
- AND requires both side inputs, OR accepts either, XOR accepts exactly one, XNOR accepts matching inputs, NAND and NOR invert AND/OR, and NOT inverts the left input only.
- Gate state is recomputed on neighbor changes by the logical server.
- These are foundational combinational gates; timers, pulse shaping, latches, bundled buses and compact multipart gate assemblies remain future work.

 
## Mekanism redstone interoperability
- RedPower wires and logic gates expose their output through Minecraft's standard redstone signal methods; they do not depend on Mekanism classes or require Mekanism to be installed.
- Mekanism 1.21.x machine redstone control checks the vanilla neighbor-signal API (Level.hasNeighborSignal); bounding-block handling also reads Level.getBestNeighborSignal. RedPower output must therefore be visible to both methods.
- Regression tests assert both boolean redstone detection and the exact 0–15 level at an adjacent machine position. A separate test checks a directional gate output into that same API surface.
- Reference implementation: https://github.com/mekanism/Mekanism/blob/1.21.x/src/main/java/mekanism/common/tile/base/TileEntityMekanism.java and https://github.com/mekanism/Mekanism/blob/1.21.x/src/main/java/mekanism/common/tile/TileEntityBoundingBlock.java.
- This is redstone-control compatibility, not yet Mekanism energy-cable compatibility. FE/Joule energy transfer remains a separate future integration.

 
## Timer — initial behavior
- The Timer is a floor-mounted pulse source. It emits a full-strength signal on the front and both horizontal sides for two ticks per cycle; the rear is the redstone stop input.
- The default interval is 40 ticks (two seconds). Empty-hand interaction cycles through 10, 20, 40, 80, 160 and 320 ticks; the selected interval is shown in the action bar. A powered rear input pauses the countdown and suppresses output until released.
- Interval, remaining time to the next pulse and active pulse duration are stored in block-entity data.
- Output uses the same vanilla redstone signal methods as the other RedPower digital components, so adjacent Mekanism redstone-control inputs can detect it.
- Latches, pulse shaping and GUI-based fine-grained interval configuration remain planned.

 
## Screwdriver
- The reusable screwdriver rotates any horizontal-facing RedPower machine or logic component in place.
- Normal use rotates clockwise; sneak-use rotates counter-clockwise.
- The rotation is applied through the block state, preserving the block entity and triggering normal neighbor updates. Components without a horizontal facing are intentionally unaffected.

 
## Sequencer
- The Sequencer is a four-output, world-time-synchronised digital component. It emits full-strength redstone on exactly one horizontal side at a time and advances clockwise by default.
- The active step is derived from world day time and the configured interval, so changing world time can immediately change the active output, matching the legacy time-synchronised behavior.
- Empty-hand interaction cycles the step interval. The screwdriver's sneak-use toggles clockwise/counter-clockwise progression; regular screwdriver use rotates the sequencer's facing.
- It has no redstone input or stop state. The current output is a standard vanilla redstone signal, so adjacent Mekanism redstone-control inputs can read it.
- Current step intervals are presets; a dedicated GUI for exact timing is still planned.

 
## Lumar and RedPower Lamps
- Sixteen Lumar colors are registered as crafting materials.
- Standard Lamps illuminate when any adjacent vanilla redstone signal is present; Inverted Lamps illuminate when no adjacent signal is present.
- Both variants use a color-specific casing, but emit ordinary white Minecraft block light at level 15 while lit; their light color does not follow the casing dye.
- The reconstructed Lumar recipe uses redstone dust, glowstone dust and matching dye; lamp recipes use two matching Lumar, glass panes and either redstone dust or a redstone torch for the inverted variant.
- Fixture and Cage Lamp shapes are not implemented yet.


## Mekanism interoperability contract
- No mandatory Mekanism compile-time or runtime dependency is used.
- Mekanism 1.21.x `TileEntityMekanism.updatePower()` samples `level.hasNeighborSignal(getBlockPos())`; `isRedstoneActivated()` applies DISABLED, HIGH, LOW or PULSE behavior to that state.
- RedPower signal sources must be visible through vanilla `getSignal`, neighbor updates and 0–15 signal queries. Red Alloy Wire also exposes a matching direct signal for consumers using `getDirectSignalTo`.
- GameTests verify Red Alloy Wire, logic gate, Timer and Sequencer outputs through vanilla neighbor-signal queries; no Mekanism classes are loaded by RedPower's common code.
 
## Toggle Latch
- One rear input and one front output, oriented horizontally.
- The output toggles only on a rising edge (unpowered → powered); a falling edge only rearms the input detector.
- Both the output state and previous input state are stored in block state, so they persist through chunk unload and save/reload.
- Output uses the vanilla 0–15 redstone signal contract, including direct signal, and can drive Mekanism machine redstone control.

## Red Alloy Wire extended range
- Internal cable strength is stored from 0 to 255. Each connected cable cell consumes one internal level.
- Vanilla redstone consumers receive a 0–15 value using the 17:1 conversion scale, preserving Minecraft and Mekanism interoperability.
- Uninsulated wire can connect to any insulated color. Insulated wires connect to uninsulated wire or a matching insulated color, but do not bridge different insulated colors.
- Tests cover full-range attenuation, signal conversion and a mixed uninsulated/insulated cable run.
## State Cell
- The facing side is the input, the left side is the sustained primary output, and the rear side is the completion-pulse output.
- While input is high, the primary output is held high and the trailing countdown is reset.
- When input falls, the primary output remains high for the selected interval. Reasserting input before expiry resets the interval and suppresses completion.
- At expiry, the primary output turns off and the rear output emits a two-tick pulse.
- The interval, remaining countdown, input latch and completion pulse state are saved in the block entity. Outputs use vanilla redstone signals and can control Mekanism machines.
## RS Latch
- The left side is Set and the right side is Reset, relative to its horizontal facing.
- Set stores an active output; removing the Set input does not clear it.
- Reset clears the stored output and has priority when Set and Reset are simultaneously powered.
- Output is emitted only toward the front using vanilla 0–15 direct and neighbor redstone signals, including Mekanism machine control.
## Pulse Former
- The facing side is the input and the opposite side is the output.
- Each rising input edge emits one two-tick full-strength output pulse.
- Holding the input high does not repeat the pulse; the input must return low before another rising edge can fire.
- The two-tick pulse and last input state are persisted in the block entity. Output uses vanilla neighbor and direct redstone signals, including Mekanism machine control.
## Synchronizer
- The left and right horizontal sides are event inputs, the facing side is the output, and the rear side is Lock/Reset.
- A rising edge on either input is remembered independently. When both inputs have fired, the block emits one two-tick output pulse and clears both remembered states.
- While the rear Lock/Reset input is active, both remembered inputs and any output pulse are cleared. Inputs held high during lock are not counted until they return low and rise again.
- The output is exposed through vanilla 0–15 direct and neighbor redstone signals for Mekanism machine control.
## Counter
- The left side is the plus input and the right side is the minus input, relative to the facing direction.
- Each rising edge changes the signed count by its configured increment or decrement; a held input is counted only once until it returns low.
- Count is clamped from negative maximum to positive maximum. The front output activates at the positive limit and the rear output at the negative limit.
- Maximum, increment and decrement are saved in the block entity. Sneak-use cycles the selected setting; ordinary use increments that setting with wraparound.
- Both outputs use vanilla 0–15 redstone signals for compatibility with Mekanism machine control.
## Pneumatic Tube network and Transposer — initial implementation
- Pneumatic Tube segments connect in six directions to other tubes, Transposers facing the tube, and adjacent blocks exposing NeoForge `Capabilities.ItemHandler.BLOCK`.
- The Transposer faces the tube network and pulls from an inventory on its rear side only on a rising redstone edge; a held-high signal does not repeat transfers until the input returns low and rises again. It searches the connected tube graph in a deterministic breadth-first traversal, capped at 256 loaded tube segments; it never loads an unloaded chunk.
- One source stack (up to 64 items) is transferred per pulse. Full or incompatible inventories are skipped in favor of the next reachable endpoint. Source extraction and destination insertion are simulated before the actual transfer; unexpected remainders are returned to the source or dropped at the Transposer so items are not silently deleted.
- The Alloy Furnace exposes its WorldlyContainer slots through NeoForge's standard sided `IItemHandler` capability.
- This first version routes stacks logically and flashes the Transposer while active. Visible item entities inside tubes, persistent in-flight packets, filters, sorting priorities and tube color variants are planned follow-ups.