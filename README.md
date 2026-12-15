# RedStone Anywhere

**An independently developed Paper implementation inspired by Sticky Redstone, created with permission from [SuperMartijn642](https://github.com/SuperMartijn642).**

RedStone Anywhere adds separately obtainable redstone components mounted to any of the six faces of a support block. Vanilla redstone items and blocks are not replaced.

## Components

- Sticky Redstone Dust
- Sticky Redstone Torch
- Sticky Repeater
- Sticky Comparator

## Features

- Six-face attachment with saved orientation and persistent placements.
- Custom item identities, display entities, placement/removal, support-block drops, explosion cleanup and piston-movement cleanup.
- Display restoration after server restart.
- Dust network propagation with 0–15 signal strength and distance attenuation.
- Dust connections between adjacent mounted faces and components sharing a virtual component position.
- Sticky torch inversion, delayed toggling and burnout protection.
- Repeater 1–4 redstone-tick delays, directional input/output and side locking.
- Comparator compare/subtract modes, side input and container fullness signal.
- Sneak-right-click a mounted repeater to cycle its delay; sneak-right-click a mounted comparator to switch modes.
- Configurable crafting recipes and component toggles.
- Bundled resource pack with the four original item textures used with permission.
- Java 25 / Paper 26.4 build and GitHub Actions artifact.

## Resource pack

The plugin exports plugins/RedStoneAnywhere/RedStoneAnywhere-Resource-Pack.zip on startup. Host the ZIP at a direct HTTPS URL and set it in server.properties:

~~~properties
resource-pack=https://your-host.example/RedStoneAnywhere-Resource-Pack.zip
~~~

The pack is generated from src/main/resourcepack, bundled in the plugin JAR and exported into the plugin data folder. The server operator must host it; the plugin does not create a public hosting URL.

## Commands

- /redstoneanywhere give <dust|torch|repeater|comparator>
- /redstoneanywhere delay <1-4> — set the delay of the repeater you're looking at.
- /redstoneanywhere mode — toggle compare/subtract mode on the comparator you're looking at.
- /redstoneanywhere reload

Permission: redstoneanywhere.admin (operators by default).

## Building

Requires JDK 25.

Windows: gradlew.bat build

Linux/macOS: ./gradlew build

The plugin JAR is generated in build/libs/.

## Compatibility notes

The original Fabric mod registers real custom blocks and integrates directly into Minecraft's redstone wire evaluator and neighbor-update engine. A Paper plugin using the stable Bukkit API cannot register those block states or replace the vanilla wire evaluator. This implementation therefore represents mounted components with persistent entities and simulates their network signals, exposing output through Bukkit redstone events. It aims to reproduce the component behavior while preserving vanilla blocks, but cannot guarantee exact visual wire connections or full parity with every vanilla redstone contraption. In-game testing on the target Paper build is required before declaring complete parity.

## Credits

The four item textures are used with permission from SuperMartijn642, creator of [Sticky Redstone](https://github.com/SuperMartijn642/StickyRedstone). Texture attribution is included in the resource pack.

RedStone Anywhere is unofficial and is not affiliated with or endorsed by SuperMartijn642, Mojang, or Microsoft. Minecraft is a trademark of Microsoft Corporation.
