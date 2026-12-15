# RedStone Anywhere

**An independently developed Paper implementation inspired by Sticky Redstone, created with permission from [SuperMartijn642](https://github.com/SuperMartijn642).**

RedStone Anywhere adds separately obtainable redstone components that can be mounted to any of the six faces of a support block. It does not replace vanilla redstone items or blocks.

## Components

- Sticky Redstone Dust
- Sticky Redstone Torch
- Sticky Repeater
- Sticky Comparator

## Implemented

- Paper 26.4 target and Java 25 toolchain.
- Persistent, face-aware placement records.
- Custom items identified with Persistent Data Containers and custom item-model keys.
- Six-face placement, facing storage, display restoration, removal and item drops.
- Placement data saved in plugins/RedStoneAnywhere/placements.yml.
- Dust connections across tangent directions and around edges of a shared support block.
- 0–15 dust signal propagation with attenuation and vanilla/custom power input.
- Sticky torch inversion.
- Repeater delay settings from 1–4 redstone ticks.
- Comparator compare/subtract modes and container fullness signal calculation.
- A Bukkit redstone-event bridge for exposing simulated component signal strength.
- Configurable crafting recipes.
- Bundled resource pack containing the four permitted original item textures.
- GitHub Actions build using Java 25.

## Resource pack setup

The plugin exports plugins/RedStoneAnywhere/RedStoneAnywhere-Resource-Pack.zip on startup. Host that ZIP at a direct HTTPS URL, then set the URL in server.properties:

~~~properties
resource-pack=https://your-host.example/RedStoneAnywhere-Resource-Pack.zip
~~~

The plugin creates the pack but cannot host a public download URL by itself. The ZIP is also produced at build/generated/resourcepack/ and bundled into the plugin JAR.

## Commands

- /redstoneanywhere give <dust|torch|repeater|comparator>
- /redstoneanywhere delay <1-4> — set the delay of the repeater you're looking at.
- /redstoneanywhere mode — toggle compare/subtract mode on the comparator you're looking at.
- /redstoneanywhere reload

Permission: redstoneanywhere.admin (operators by default).

## Building

Requirements: JDK 25. The Gradle wrapper downloads Gradle 9.2.1.

Windows:
~~~bat
gradlew.bat build
~~~

Linux/macOS:
~~~bash
./gradlew build
~~~

The plugin JAR is generated in build/libs/.

## Notes

This is a Paper plugin implementation, not a fork of the original Fabric source. The custom redstone network is simulated server-side and integrates through Bukkit's redstone events. Exact parity with Minecraft's internal redstone update engine depends on the target Paper build and should be validated in-game. The resource pack must be hosted by the server operator for clients to receive custom textures.

## Credits

The four item textures in the bundled resource pack are used with permission from SuperMartijn642, creator of [Sticky Redstone](https://github.com/SuperMartijn642/StickyRedstone). Attribution is included in the resource pack.

RedStone Anywhere is unofficial and is not affiliated with or endorsed by SuperMartijn642, Mojang, or Microsoft. Minecraft is a trademark of Microsoft Corporation.
