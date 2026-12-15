# RedStone Anywhere

**An independently developed Paper implementation inspired by Sticky Redstone, created with permission from [SuperMartijn642](https://github.com/SuperMartijn642).**

---

## About

RedStone Anywhere is a Paper plugin project that aims to bring face-mounted redstone components to Minecraft servers, including walls and ceilings.

This is an independent implementation, not a conversion or redistribution of the original Fabric source. Permission to recreate and publicly redistribute the functionality was granted by SuperMartijn642. This project uses its own name, code, and assets.

## Components

- Sticky Redstone Dust
- Sticky Redstone Torch
- Sticky Repeater
- Sticky Comparator

## Current Implementation

- Paper 26.3+ project targeting Java 25.
- Gradle wrapper included for Windows, Linux, and macOS.
- Custom component items identified with Persistent Data Containers.
- Right-click placement records a component against one of the six faces of a support block.
- Item-display entities provide a persistent visual representation.
- Placement records are saved to `plugins/RedStoneAnywhere/placements.yml`.
- Breaking a support block removes its attached component records and display entities.
- Dust network graph supports tangent connections and turns between adjacent faces on the same support block.
- A simulated 0-15 dust power calculation reads nearby vanilla block power and attenuates power through connected dust.
- Block placement and vanilla redstone changes trigger nearby network recalculation.
- Basic unit tests cover face-state mapping and direction helpers.

## Important Limitations

This is an early server-side implementation, not feature-complete parity with the Fabric mod.

A normal Paper plugin cannot register arbitrary new vanilla block types or replace Minecraft's internal redstone wire evaluator through the stable Bukkit API. The current plugin therefore represents components with persistent item-display entities and keeps a separate simulated dust network.

The current power calculation is internal to the plugin. It does **not** yet make custom dust behave as native redstone wire or provide vanilla-compatible output to pistons, doors, repeaters, comparators, and other redstone components. Sticky torch, repeater, and comparator timing/logic are also not implemented yet.

Those limitations need to be addressed and tested before this should be used as a replacement for the original mod in redstone-heavy worlds.

## Building

Requirements:

- JDK 25
- No system Gradle installation required; the wrapper downloads Gradle 9.2.1.

On Windows:

```bat
gradlew.bat build
```

On Linux/macOS:

```bash
./gradlew build
```

The plugin jar will be generated in `build/libs/`.

## Commands

- `/redstoneanywhere give <dust|torch|repeater|comparator>`
- `/redstoneanywhere reload`

Permission: `redstoneanywhere.admin` (operators by default).

## Original Project

- [Sticky Redstone on Modrinth](https://modrinth.com/mod/sticky-redstone)
- [Sticky Redstone on GitHub](https://github.com/SuperMartijn642/StickyRedstone)

## Credits and Disclaimer

Special thanks to SuperMartijn642 for creating Sticky Redstone and granting permission to independently recreate its functionality for Paper.

RedStone Anywhere is unofficial and is not affiliated with, maintained by, or endorsed by SuperMartijn642, Mojang, or Microsoft. Minecraft is a trademark of Microsoft Corporation.
