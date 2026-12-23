---
title: Using AI and editors
description: Let an AI assistant or your editor help you write programs.
---

# Using AI and editors

## AI assistants

AI assistants often know the original Plethora, or make up methods. Give them this documentation to prevent that.

- **Chatting:** paste the contents of [llms-full.txt](https://wendelstein7.github.io/Plethora-Fabric/llms-full.txt) into
  the chat or attach it as a file. It has all of this documentation.
- **Tools which can read websites:** give them the address of
  [llms.txt](https://wendelstein7.github.io/Plethora-Fabric/llms.txt). It lists all pages, so they can read what they need.
- **A single page:** add `.md` to its address to get it as plain Markdown.

It also helps to tell the assistant which modules you have, and whether they are in a neural interface, a manipulator, a
turtle or a pocket computer.

For example:

> Read https://wendelstein7.github.io/Plethora-Fabric/llms.txt. Write a program for my neural interface, with overlay
> glasses and an entity sensor, which warns me when a creeper is close.

## Your editor

The [type definitions](https://wendelstein7.github.io/Plethora-Fabric/plethora.lua) let your editor complete the methods
of Plethora, show their descriptions, and warn you about mistakes. They work with the
[Lua language server](https://luals.github.io), which is available for Visual Studio Code and most other editors.

1. Save the file somewhere in your project.
2. Tell your editor what your peripheral is:

```lua
local ni = peripheral.wrap("back") --[[@as plethora.NeuralInterface]]
local canvas = ni.canvas()
canvas.addText({ 10, 10 }, "Your editor knows this method")
```

These are the types you can use:

| Type | For |
| --- | --- |
| `plethora.NeuralInterface` | The modules in a neural interface |
| `plethora.Manipulator` | The modules in a manipulator |
| `plethora.Scanner`, `plethora.Sensor`, … | A single module |
| `plethora.TurtleKinetic` | The kinetic augment of a turtle |
| `plethora.RedstoneIntegrator` | A redstone integrator |
| `plethora.Furnace`, `plethora.BrewingStand`, `plethora.Sign` | Blocks of Minecraft |

The functions of CC: Tweaked itself are not part of this.
