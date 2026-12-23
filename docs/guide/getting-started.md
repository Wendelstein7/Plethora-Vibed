---
title: Getting started
description: What Plethora adds, and your first program.
---

# Getting started

Plethora adds **modules** to Minecraft: items such as a block scanner or a laser, which your
[CC: Tweaked](https://tweaked.cc) computers can use. This guide shows how to connect one to a computer.

You need to know the basics of CC: Tweaked, such as how to write and run a program.

## The modules

| Module | What it does |
| --- | --- |
| [Block scanner](../reference/scanner.md) | Finds and inspects the blocks around you |
| [Entity sensor](../reference/sensor.md) | Finds and inspects players, mobs and items |
| [Introspection module](../reference/introspection.md) | Reads and changes the inventory of a player |
| [Frickin' laser beam](../reference/laser.md) | Fires lasers |
| [Kinetic augment](../reference/kinetic.md) | Moves you, or lets a turtle use items like a player |
| [Overlay glasses](../reference/glasses.md) | Draw on your screen and in the world |
| [Keyboard](../guide/neural-interface.md#typing) | Lets you type while you walk around |

All recipes are in Minecraft's recipe book.

## Where modules go

| | Manipulator | Neural interface | Turtle | Pocket computer |
| --- | --- | --- | --- | --- |
| Block scanner | ✓ | ✓ | ✓ | ✓ |
| Entity sensor | ✓ | ✓ | ✓ | ✓ |
| Introspection module | ✓ (bound) | ✓ | | ✓ |
| Frickin' laser beam | ✓ | ✓ | ✓ | ✓ |
| Kinetic augment | | ✓ | ✓ | ✓ |
| Overlay glasses | | ✓ | | |
| Keyboard | | ✓ | | ✓ |

- A **manipulator** is a block which makes modules available to the computer next to it. The Mk I holds one module, and
  the Mk II holds five. Right-click a slot with a module to insert it, or with an empty hand to take it out.
- A **[neural interface](../guide/neural-interface.md)** is a computer you wear on your face.
- **Turtles and pocket computers** hold modules as an upgrade, just like a modem. This does not work for a scanner or
  sensor with [a higher level](../guide/scanner-and-sensor.md#upgrades).

"Bound" means that the module has to know which player it belongs to: sneak and right-click while holding it.

## Your first program

1. Place a manipulator next to a computer.
2. Right-click the manipulator with a block scanner.
3. Run this on the computer:

```lua
local scanner = peripheral.find("manipulator")

local counts = {}
for _, block in ipairs(scanner.scan()) do
  counts[block.name] = (counts[block.name] or 0) + 1
end

for name, count in pairs(counts) do
  print(count .. "x " .. name)
end
```

It lists all blocks within 8 blocks of the manipulator.

## Finding a module

How to get hold of the methods depends on where the module is:

```lua
-- A manipulator next to the computer. All of its modules are available at once.
local manipulator = peripheral.find("manipulator")

-- A neural interface, also with all of its modules at once
local interface = peripheral.wrap("back")

-- The upgrade of a turtle or pocket computer
local scanner = peripheral.find("plethora:scanner")
```

Not sure which methods you have? Ask for them:

```lua
local manipulator = peripheral.find("manipulator")
for name, description in pairs(manipulator.getDocs()) do
  print(name, description)
end
```

## What now?

- Read about [positions and directions](../guide/scanner-and-sensor.md), which almost every program needs.
- Build a [neural interface](../guide/neural-interface.md), and draw on your screen with [glasses](../guide/glasses.md).
- Copy one of the [examples](../guide/examples.md) and change it.
