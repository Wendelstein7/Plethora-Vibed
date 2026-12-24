[Plethora: Vibed docs](../README.md) › [Guides](README.md) › Getting started

# Getting started

Plethora adds **modules** to Minecraft: items such as a block scanner or a laser, which your
[CC: Tweaked](https://tweaked.cc) computers can use. This guide shows how to connect one to a computer.

You need to know the basics of CC: Tweaked, such as how to write and run a program.

## The modules

| | Module | What it does |
| --- | --- | --- |
| <img src="../images/items/module_scanner.png" alt="Block scanner" width="32"> | [Block scanner](../items/scanner.md) | Finds and inspects the blocks around you |
| <img src="../images/items/module_sensor.png" alt="Entity sensor" width="32"> | [Entity sensor](../items/sensor.md) | Finds and inspects players, mobs and items |
| <img src="../images/items/module_introspection.png" alt="Introspection module" width="32"> | [Introspection module](../items/introspection.md) | Reads and changes the inventory of a player |
| <img src="../images/items/module_laser.png" alt="Frickin' laser beam" width="32"> | [Frickin' laser beam](../items/laser.md) | Fires lasers |
| <img src="../images/items/module_kinetic.png" alt="Kinetic augment" width="32"> | [Kinetic augment](../items/kinetic.md) | Moves you, or lets a turtle use items like a player |
| <img src="../images/items/module_glasses.png" alt="Overlay glasses" width="32"> | [Overlay glasses](../items/glasses.md) | Draw on your screen and in the world |
| <img src="../images/items/module_keyboard.png" alt="Keyboard" width="32"> | [Keyboard](../items/keyboard.md) | Lets you type while you walk around |

Three normal items of Minecraft are modules as well:

| | Module | What it does |
| --- | --- | --- |
| <img src="../images/items/clock.png" alt="Clock" width="32"> | [Clock](../items/clock.md) | Tells the time and the phase of the moon |
| <img src="../images/items/daylight_detector.png" alt="Daylight sensor" width="32"> | [Daylight sensor](../items/daylight-detector.md) | Tells how light it is and what the weather is |
| <img src="../images/items/note_block.png" alt="Note block" width="32"> | [Note block](../items/note-block.md) | Plays notes and other sounds |

## Other items and blocks

| | Item | What it does |
| --- | --- | --- |
| <img src="../images/items/neural_interface.png" alt="Neural interface" width="32"> | [Neural interface](../items/neural-interface.md) | A computer you wear on your face |
| <img src="../images/items/neural_connector.png" alt="Neural connector" width="32"> | [Neural connector](../items/neural-connector.md) | Opens the screen of your neural interface |
| <img src="../images/items/manipulator_mark_1.png" alt="Manipulator Mk I" width="32"> | [Manipulator Mk I](../items/manipulator-mark-1.md) | A block which holds one module |
| <img src="../images/items/manipulator_mark_2.png" alt="Manipulator Mk II" width="32"> | [Manipulator Mk II](../items/manipulator-mark-2.md) | A block which holds five modules |
| <img src="../images/items/redstone_integrator.png" alt="Redstone integrator" width="32"> | [Redstone integrator](../items/redstone-integrator.md) | A block which reads and gives redstone signals on all sides |

Each of these has its own page, with its recipe, where it fits, its methods and a program to try.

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
| Clock, daylight sensor and note block | ✓ | ✓ | ✓ | ✓ |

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
- Copy one of the [examples](../examples/README.md) and change it.

---

[Index](../README.md) | [Scanner and sensor →](scanner-and-sensor.md)
