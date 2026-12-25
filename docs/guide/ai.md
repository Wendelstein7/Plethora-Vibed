[Plethora: Vibed docs](../README.md) › [Guides](README.md) › Using AI and editors

# Using AI and editors

## AI assistants

AI assistants often know the original Plethora, or invent methods that do not exist. Give them this documentation to prevent that.

- **Chatting:** attach [llms-full.txt](../llms-full.txt) to the chat, or paste its contents. It has all of this
  documentation in a single file, including the example programs.
- **Tools which can open files or links**, such as coding assistants: give them the path or a link to [llms.txt](../llms.txt). It has the most
  important facts and a list of all pages, so they can read what they need.
- **A single page:** all pages are Markdown, so you can copy or attach just the one you need.

These files are part of the repository of Plethora. Take them from the same version as the mod you are playing with.

It also helps to tell the assistant which modules you have, and whether they are in a neural interface, a manipulator, a
turtle or a pocket computer.

For example:

> Read docs/llms.txt. Write a program for my neural interface, with overlay glasses and an entity sensor, which warns me
> when a creeper is close.

## Your editor

The [type definitions](../plethora.lua) let your editor complete the methods of Plethora, show their descriptions, and warn
you about mistakes. They work with the [Lua language server](https://luals.github.io), which is available for Visual Studio
Code and most other editors.

1. Save the file somewhere in your project.
2. Tell your editor what your peripheral is:

```lua
local neuralInterface = peripheral.wrap("back") --[[@as plethora.NeuralInterface]]
local canvas = neuralInterface.canvas()
canvas.addText({ 10, 10 }, "Your editor knows this method")
```

These are the types you can use:

| Type | For |
| --- | --- |
| `plethora.NeuralInterface` | The modules in a neural interface |
| `plethora.Manipulator` | The modules in a manipulator |
| `plethora.Scanner`, `plethora.Sensor`, … | A single module |
| `plethora.Clock`, `plethora.DaylightSensor`, `plethora.NoteBlock` | Modules from Minecraft, or the block itself |
| `plethora.TurtleKinetic` | The kinetic augment of a turtle |
| `plethora.RedstoneIntegrator` | A redstone integrator |
| `plethora.Furnace`, `plethora.BrewingStand`, `plethora.Sign` | Blocks of Minecraft |

The functions of CC: Tweaked itself are not part of this.

---

[← Coming from the original](original.md) | [Index](../README.md) | [Block scanner →](../items/scanner.md)
