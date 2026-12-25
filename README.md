# Plethora: Vibed

Give your [CC: Tweaked](https://tweaked.cc) computers eyes, hands and lasers, on Minecraft 26.3 with Fabric.

![A small base with a lot of information on the screen: health, time, a radar, nearby mobs, and ores behind the rocks](docs/images/dashboard.png)

*The panels, the radar and the coloured boxes are drawn by [one of our example programs](docs/examples/dashboard.lua), which you can use and change.*

Plethora adds **modules** to Minecraft: items which let your programs scan the blocks around you, sense mobs, move items,
fire lasers, fly, and draw on your screen or in the world. Put them in a manipulator, a turtle or a pocket computer. Or wear
them on your face, in a neural interface: a computer which goes wherever you go.

| | Item | What it does |
| --- | --- | --- |
| <img src="docs/images/items/module_scanner.png" alt="Block scanner" width="32"> | [Block scanner](docs/items/scanner.md) | Finds and inspects the blocks around you, such as ores |
| <img src="docs/images/items/module_sensor.png" alt="Entity sensor" width="32"> | [Entity sensor](docs/items/sensor.md) | Finds and inspects players, mobs and items |
| <img src="docs/images/items/module_introspection.png" alt="Introspection module" width="32"> | [Introspection module](docs/items/introspection.md) | Reads and changes the inventory of a player |
| <img src="docs/images/items/module_laser.png" alt="Frickin' laser beam" width="32"> | [Frickin' laser beam](docs/items/laser.md) | Fires lasers, which hurt mobs and break blocks |
| <img src="docs/images/items/module_kinetic.png" alt="Kinetic augment" width="32"> | [Kinetic augment](docs/items/kinetic.md) | Launches you into the air, or lets a turtle use items like a player |
| <img src="docs/images/items/module_glasses.png" alt="Overlay glasses" width="32"> | [Overlay glasses](docs/items/glasses.md) | Draw on your screen and in the world |
| <img src="docs/images/items/module_keyboard.png" alt="Keyboard" width="32"> | [Keyboard](docs/items/keyboard.md) | Lets you type while you walk around, or from a distance |
| <img src="docs/images/items/clock.png" alt="Clock" width="32"> | [Clock](docs/items/clock.md) | Minecraft's own clock, which tells programs the time |
| <img src="docs/images/items/daylight_detector.png" alt="Daylight sensor" width="32"> | [Daylight sensor](docs/items/daylight-detector.md) | Minecraft's own daylight sensor, which tells programs how light it is and what the weather is |
| <img src="docs/images/items/note_block.png" alt="Note block" width="32"> | [Note block](docs/items/note-block.md) | Minecraft's own note block, which plays notes and other sounds |
| <img src="docs/images/items/neural_interface.png" alt="Neural interface" width="32"> | [Neural interface](docs/items/neural-interface.md) | A computer you wear on your face, with room for five modules |
| <img src="docs/images/items/neural_connector.png" alt="Neural connector" width="32"> | [Neural connector](docs/items/neural-connector.md) | Opens the screen of your neural interface |
| <img src="docs/images/items/manipulator_mark_1.png" alt="Manipulator Mk I" width="32"> | [Manipulator Mk I](docs/items/manipulator-mark-1.md) | A block which lets computers use one module |
| <img src="docs/images/items/manipulator_mark_2.png" alt="Manipulator Mk II" width="32"> | [Manipulator Mk II](docs/items/manipulator-mark-2.md) | A block which lets computers use five modules at once |
| <img src="docs/images/items/redstone_integrator.png" alt="Redstone integrator" width="32"> | [Redstone integrator](docs/items/redstone-integrator.md) | A block which reads and gives redstone signals on all sides |

## About this fork

**Plethora: Vibed** is an unofficial fork of [SwitchCraft's Fabric port](https://github.com/SwitchCraftCC/Plethora-Fabric) of
[SquidDev's original Plethora](https://github.com/SquidDev-CC/plethora). It was ported to recent Minecraft versions with
extensive use of an LLM (Claude Opus 5.6).

- It exists for one reason: having Plethora on an up-to-date version of Minecraft. It is explicitly **not** a continuation of
  SquidDev's creation.
- It adds no creativity or ideas of its own. All the fun and creativity came from SquidDev and the other contributors.
- SquidDev does not endorse or support this fork in any way. Please do not bother SquidDev or SwitchCraft with problems you
  have with it.
- There is no guarantee that it is free of bugs, or that it will get updates.

## Installation

Download the jar from the [releases page](https://github.com/Wendelstein7/Plethora-Vibed/releases), and put it in your `mods`
folder. The server and all players need it, together with:

| Required | Version |
| --- | --- |
| [Minecraft](https://www.minecraft.net) with [Fabric](https://fabricmc.net/use/installer) | 26.3, with Fabric Loader 0.19.4 or newer |
| [Fabric API](https://modrinth.com/mod/fabric-api) | 0.166.2 or newer |
| [Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin) | 1.14.2 or newer |
| [CC: Tweaked](https://modrinth.com/mod/cc-tweaked) | 1.122.0 or newer |

You do not need these mods, but they work well with Plethora:

| Optional | Version | What it does |
| --- | --- | --- |
| [Trinkets Updated](https://modrinth.com/mod/trinkets-updated) | 4.2.1 or newer | Adds a face slot for the neural interface. |
| [Mod Menu](https://modrinth.com/mod/modmenu) | Any | Lets you change the settings in the game. |

To put on a neural interface, hold it and right-click:

- It goes in your **helmet slot**. You cannot wear a helmet at the same time.
- If you have Trinkets Updated, it goes in the **face slot**. You can then also wear a helmet.

If the server has Trinkets Updated, all players need it too.

> [!WARNING]
> **Before you remove Trinkets Updated, all players must take off their neural interface.** If they do not, the game
> deletes it, together with its modules. You cannot get it back. Read
> [how to remove Trinkets Updated safely](docs/guide/neural-interface.md#adding-or-removing-trinkets-updated).

Items, blocks and settings from Plethora for Minecraft 1.20.1 are **not** converted. Make a backup of your world first.

## Documentation

**[Read the documentation](docs/README.md)**. It is part of this repository, so it always matches this version of the mod.

- **[Getting started](docs/guide/getting-started.md)**, and other [guides](docs/guide/README.md) about positions, drawing and
  energy
- **[Items and blocks](docs/items/README.md):** a page for each of the above, with its crafting recipe, where it fits, all of its
  Lua methods and a program to try
- **[Example programs](docs/examples/README.md):** an ore finder, a radar, a jetpack, a laser turret and more
- **[Reference](docs/reference/README.md):** everything you can draw, and everything you can find out about blocks, items and
  entities
- **[Coming from the original](docs/guide/original.md):** what to change in your old programs
- **[AI assistants and editors](docs/guide/ai.md):** all of this in a single file, and types for the Lua language server

## Development

Found a bug? [Open an issue](https://github.com/Wendelstein7/Plethora-Vibed/issues) here, along with your `latest.log`.
Contributions are welcome, but it is possible that nobody has time to look at them.

Building requires JDK 25.

| Command | What it does |
| --- | --- |
| `./gradlew build` | Runs the server tests and builds the mod, which can then be found in `build/final` |
| `./gradlew runGameTest` | Runs the server tests, and checks the documentation |
| `./gradlew runClientGameTest` | Runs the client tests, and saves screenshots to `build/run/clientGameTest/screenshots` |
| `./gradlew runProductionClientGameTest` | Runs the client tests against the final jar |
| `./gradlew runGameTestWithoutTrinkets` | Runs the server tests against the final jar, without Trinkets Updated |
| `./gradlew runClientGameTestWithoutTrinkets` | Runs the client tests against the final jar, without Trinkets Updated |
| `./gradlew runDatagen` | Updates the files in `src/generated` |
| `./gradlew generateDocs` | Updates the documentation. See [how it is made](src/docs/README.md). |

## License

Plethora is available under the [MIT license](LICENSE), and so is this fork. You can use it in modpacks. All credit goes to
SquidDev, Lemmmy and [everybody else who worked on it](https://github.com/SwitchCraftCC/Plethora-Fabric/graphs/contributors).
