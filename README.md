# Plethora-Fabric

Plethora is a ComputerCraft/CC:Tweaked peripheral provider for Minecraft 26.3. Plethora-Fabric is a port of 
[Plethora](https://github.com/SquidDev-CC/plethora) for Fabric. It aims to provide both metadata and
peripherals for vanilla Minecraft and (*TODO*) mainstream mods.

Plethora also adds a series of "modules" to the game. These modules can be used by the player with varying success.
They really come in to their element when put in a manipulator, providing a series of methods which allow
interacting with your environment. This includes:
- Introspection: investigating the current player's inventory (and ender chest)
- Scanner: scans blocks in an area, gathering metadata about them.
- Sensor: scans entities in an area. Like the scanner this allows getting metadata.
- Frickin' laser beam. It fires lasers.
- Kinetic augment: allows remote access to your muscles, making them even stronger than before.

If you've ever wanted to embed a computer in your skull then today is your lucky day. Plethora provides a neural
interface which can be attached to your head. Using a neural connector allows you to interact with it. You can insert
modules (which will be wrapped as peripherals) and manipulate them with the built-in computer.

You can also add a kinetic augment to the neural interface. This allows it to control you in various ways.

## Port status
The port to Fabric is still ongoing. SwitchCraft's needs were prioritised in the port, but we eventually aim to support
as much of the original mod as possible. See [Coming from the original](docs/guide/original.md) for a list of differences
to the original mod, and how to migrate your code.

## Requirements
- Minecraft 26.3
- [Fabric](https://fabricmc.net/use/installer)
- [Fabric API](https://modrinth.com/mod/fabric-api)
- [CC: Tweaked](https://modrinth.com/mod/cc-tweaked)
- [Fabric Language Kotlin](https://modrinth.com/mod/fabric-language-kotlin)
- [Trinkets Updated](https://modrinth.com/mod/trinkets-updated)

Worlds, items and configs from Plethora for Minecraft 1.20.1 are not converted.

## Building
Building requires JDK 25.

- `./gradlew build`: build the mod, which can then be found in `build/final`.
- `./gradlew runGameTest`: run the server tests.
- `./gradlew runClientGameTest`: run the client tests. These save screenshots to `build/run/clientGameTest/screenshots`.
- `./gradlew runProductionClientGameTest`: run the client tests against the final jar.
- `./gradlew runDatagen`: regenerate the files in `src/generated`.

## Documentation
The documentation is in [`docs`](docs/README.md), and always matches this version of the mod:

- [Getting started](docs/guide/getting-started.md) and other guides
- [Every item and block](docs/items), with recipes, methods and a program to try
- [Methods of the 2D canvas](docs/reference/canvas-2d.md) and [metadata](docs/reference/metadata-entities.md)
- [Example programs](docs/examples)
- [Type definitions](docs/public/plethora.lua) for the Lua language server

It can also be viewed as a website, which includes files for AI tools. See [its README](docs/README.md) for how to do so.

After changing a method, run `./gradlew generateDocs` to update the documentation.

## Images
![](https://squiddev-cc.github.io/plethora/images/squids-laser.png)

> You know, I have one simple request. And that is to have ~~sharks~~ squid with frickin' laser beams attached to their heads!

![](https://squiddev-cc.github.io/plethora/images/modules.png)

> Various modules available

## Modpacks

Modpack use: **allowed**

Please note that each custom SwitchCraft mod has its own license, so check the license of each mod before using it in
your modpack.

## License

This mod and its source code is licensed under the 
[MIT license](https://github.com/SwitchCraftCC/Plethora-Fabric/blob/HEAD/LICENSE).
