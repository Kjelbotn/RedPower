# Contributing

## Requirements
- JDK 21
- Git
- IntelliJ IDEA or another Java IDE with Gradle support

## Build
Use the Gradle wrapper after it is committed. The first build downloads Minecraft and NeoForge development dependencies.

## Rules
- Keep common/server logic independent of client classes.
- Add tests for signal, transport, persistence and inventory behavior.
- Avoid mixing broad refactors with gameplay changes.
- Document fidelity decisions and deviations.
- Only add code/assets with clear redistribution rights.