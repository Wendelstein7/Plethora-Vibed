<!-- Generated from Navigation.kt. Run ./gradlew generateDocs after changing it. -->

# Plethora: Vibed documentation

Plethora is an addon for [CC: Tweaked](https://tweaked.cc). It gives your computers eyes, hands and lasers: scan the blocks
around you, sense mobs, move items, fly, and draw on your screen or in the world.

![A small base with a lot of information on the screen: health, time, a radar, nearby mobs, and ores behind the rocks](images/dashboard.png)

The panels, the radar and the coloured boxes are drawn by one of our [example programs](examples/README.md#dashboard).

New here? Begin with [Getting started](guide/getting-started.md).

Plethora: Vibed is an unofficial fork, which was ported to recent versions of Minecraft with extensive use of an LLM. All ideas
came from SquidDev and other contributors, but SquidDev does not endorse or support it. Read more
[about this fork](../README.md#about-this-fork).

These pages are part of the mod's repository, so they describe exactly this version: **Plethora: Vibed 2.2.0 for Minecraft 26.4.1**.

## Guides

- [Getting started](guide/getting-started.md): What Plethora adds, and your first program.
- [Scanner and sensor](guide/scanner-and-sensor.md): How positions, directions and ranges work.
- [Using a neural interface](guide/neural-interface.md): A computer you wear, with modules and peripherals.
- [Drawing with glasses](guide/glasses.md): Draw on your screen and in the world.
- [Energy](guide/energy.md): Why some methods sometimes take longer.
- [Examples](examples/README.md): Complete programs to use and change.
- [Coming from the original](guide/original.md): What is different from Plethora for Minecraft 1.12.
- [Using AI and editors](guide/ai.md): Let an AI assistant or your editor help you write programs.

## Items and blocks

### Modules

| | Name | What it does |
| --- | --- | --- |
| <img src="images/items/module_scanner.png" alt="Block scanner" width="32"> | [Block scanner](items/scanner.md) | Find and inspect the blocks around you. |
| <img src="images/items/module_sensor.png" alt="Entity sensor" width="32"> | [Entity sensor](items/sensor.md) | Find and inspect players, mobs and items. |
| <img src="images/items/module_introspection.png" alt="Introspection module" width="32"> | [Introspection module](items/introspection.md) | Read and change the inventory of a player. |
| <img src="images/items/module_laser.png" alt="Frickin' laser beam" width="32"> | [Frickin' laser beam](items/laser.md) | Fire lasers at entities and blocks. |
| <img src="images/items/module_kinetic.png" alt="Kinetic augment" width="32"> | [Kinetic augment](items/kinetic.md) | Move, attack and use items, as a player or turtle. |
| <img src="images/items/module_glasses.png" alt="Overlay glasses" width="32"> | [Overlay glasses](items/glasses.md) | Draw on your screen and in the world. |
| <img src="images/items/module_keyboard.png" alt="Keyboard" width="32"> | [Keyboard](items/keyboard.md) | Type while you walk around, or from a distance. |

### Modules from Minecraft

| | Name | What it does |
| --- | --- | --- |
| <img src="images/items/clock.png" alt="Clock" width="32"> | [Clock](items/clock.md) | Find out the time, the day and the phase of the moon. |
| <img src="images/items/daylight_detector.png" alt="Daylight sensor" width="32"> | [Daylight sensor](items/daylight-detector.md) | Find out how light it is, and what the weather is. |
| <img src="images/items/note_block.png" alt="Note block" width="32"> | [Note block](items/note-block.md) | Play notes and all other sounds. |

### Other items and blocks

| | Name | What it does |
| --- | --- | --- |
| <img src="images/items/neural_interface.png" alt="Neural interface" width="32"> | [Neural interface](items/neural-interface.md) | A computer you wear on your face. |
| <img src="images/items/neural_connector.png" alt="Neural connector" width="32"> | [Neural connector](items/neural-connector.md) | Opens the screen of your neural interface. |
| <img src="images/items/manipulator_mark_1.png" alt="Manipulator Mk I" width="32"> | [Manipulator Mk I](items/manipulator-mark-1.md) | Lets computers use one module. |
| <img src="images/items/manipulator_mark_2.png" alt="Manipulator Mk II" width="32"> | [Manipulator Mk II](items/manipulator-mark-2.md) | Lets computers use five modules at once. |
| <img src="images/items/redstone_integrator.png" alt="Redstone integrator" width="32"> | [Redstone integrator](items/redstone-integrator.md) | Read and give redstone signals on all sides. |

## Reference

### Methods

- [Methods of all modules](reference/modules.md): Methods to find out which modules and methods are available.
- [2D canvas](reference/canvas-2d.md): All objects you can draw on your screen.
- [3D canvas](reference/canvas-3d.md): All objects you can draw in the world.
- [Furnaces, brewing stands and signs](reference/blocks.md): Extra methods for some of Minecraft's blocks.

### Metadata

- [Entity metadata](reference/metadata-entities.md): Everything you can find out about players, mobs and items.
- [Block metadata](reference/metadata-blocks.md): Everything you can find out about blocks.
- [Item details](reference/metadata-items.md): Everything you can find out about items.

## Files for AI assistants and editors

See [Using AI and editors](guide/ai.md) for how to use these.

- [llms.txt](llms.txt): The most important facts, and a list of all pages.
- [llms-full.txt](llms-full.txt): All pages and programs in a single file.
- [plethora.lua](plethora.lua): Type definitions for the Lua language server.
