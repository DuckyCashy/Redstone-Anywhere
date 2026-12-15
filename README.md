# RedStone Anywhere

**An independently developed Paper implementation inspired by Sticky Redstone, created with permission from [SuperMartijn642](https://github.com/SuperMartijn642).**

---

## About

RedStone Anywhere aims to bring sticky redstone components to Paper servers, including placement on walls and ceilings.

This is a remake for Paper, not a conversion of the original Fabric mod's source code. Permission to recreate and publicly redistribute the functionality was granted by SuperMartijn642. This project uses its own code, name, and visual assets.

## Planned Components

- Sticky Redstone Dust
- Sticky Redstone Torch
- Sticky Repeater
- Sticky Comparator
- Wall and ceiling placement
- Directional redstone connections and signal propagation
- Persistent placements
- Compatibility with ordinary redstone builds

## Development Status

The initial Gradle/Paper project, plugin entry point, configuration files, custom item identifiers, command foundation, and placement persistence layer have been added.

The actual wall/ceiling placement and redstone simulation are still under development. A normal Paper plugin cannot register arbitrary new vanilla block types, so these mechanics need a carefully designed server-side representation and compatibility testing.

## Building

Requirements:

- JDK 25
- Gradle 9 or a compatible Gradle installation

Build the plugin with:

```bash
gradle build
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
