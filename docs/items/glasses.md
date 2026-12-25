<!-- Generated from the code and src/docs/glasses.md. Run ./gradlew generateDocs after changing either. -->

[Plethora: Vibed docs](../README.md) › [Items and blocks](README.md) › Overlay glasses

# Overlay glasses

<img src="../images/items/module_glasses.png" alt="Overlay glasses" width="96">

Overlay glasses draw on your screen and in the world. [The guide](../guide/glasses.md) explains how to use them.

## Features

| Name of the item | Name of the module | Stacks up to |
| --- | --- | --- |
| `plethora:module_glasses` | `plethora:glasses` | 16 |

- The [2D canvas](../reference/canvas-2d.md) is for things on your screen, such as text, bars and items.
- The [3D canvas](../reference/canvas-3d.md) is for things in the world, such as boxes around blocks, also through walls.
- Only the player who wears them can see the result.

![A clock at the top of the screen](../images/pages/glasses.png)

## Crafting

![Recipe: Wireless Modem, Iron Ingot, Advanced Monitor, Iron Helmet](../images/recipes/module_glasses.png)

The rows of the crafting grid, from top to bottom:

1. Wireless Modem, Iron Ingot, Wireless Modem
2. Advanced Monitor, Advanced Monitor, Advanced Monitor
3. Iron Ingot, Iron Helmet, Iron Ingot

## Where it fits

| Place | Slot | What it adds |
| --- | --- | --- |
| [Manipulator](../items/manipulator-mark-1.md) | Any slot | Nothing |
| [Neural interface](../items/neural-interface.md) | Any of the five module slots | [`canvas`](#canvas), [`canvas3d`](#canvas3d) |
| Turtle | Does not fit |  |
| Pocket computer | Does not fit |  |

Glasses only work in a neural interface.

## Example

Shows the time at the top of your screen, as in the picture above.

```lua
-- Shows the time at the top of your screen, with a bar for how much of the day is left.
-- Needs overlay glasses.

-- The canvas is what you draw on. It keeps old drawings, so clear it first.
local canvas = peripheral.wrap("back").canvas()
canvas.clear()

-- A group keeps objects together. Positions in it start at the top left corner of the group.
-- The canvas is always 512 wide, so a group of 60 wide is in the middle at (512 - 60) / 2 = 226.
local clock = canvas.addGroup({ 226, 6 })

-- The numbers of a rectangle are: x, y, width, height and colour.
-- A colour is 0xRRGGBBAA: red, green, blue, and alpha. A lower alpha is more transparent.
clock.addRectangle(0, 0, 60, 20, 0x101010C0) -- The background
local text = clock.addText({ 8, 4 }, "", 0xFFFFFFFF)
clock.addRectangle(4, 15, 52, 2, 0x404040FF) -- The empty part of the bar
local bar = clock.addRectangle(4, 15, 0, 2, 0xFFC020FF) -- The full part, which has no width yet

while true do
  local time = os.time() -- From 0 to 24
  local isDay = time >= 6 and time < 18.5

  -- Change the objects that we already have. This is faster than drawing them again.
  text.setText(textutils.formatTime(time, true)) -- "true" is for a 24-hour clock
  text.setColour(isDay and 0xFFFFFFFF or 0x8090FFFF) -- White by day, and blue at night

  -- The day takes 12.5 hours, from 6 to 18.5. A full bar is 52 wide. At night, the bar is empty.
  bar.setSize(isDay and 52 * (18.5 - time) / 12.5 or 0, 2)
  sleep(0.5)
end
```

[Open this program as a file](../examples/clock.lua)

More programs with glasses: [ore finder](../examples/README.md#ore-finder), [radar](../examples/README.md#radar) and
[status display](../examples/README.md#status-display).

## Lua methods

The [methods of all modules](../reference/modules.md) are available as well.

### canvas

```lua
canvas(): Canvas2d
```

Get the 2D canvas, which is drawn on your screen.

**Returns** [`Canvas2d`](../reference/canvas-2d.md#canvas2d)

Returns the same [canvas](../reference/canvas-2d.md) each time.

```lua
local canvas = peripheral.wrap("back").canvas()
canvas.clear()
canvas.addText({ 10, 10 }, "Hello!")
```

### canvas3d

```lua
canvas3d(): Canvas3d
```

Get the 3D canvas, which is drawn in the world.

**Returns** [`Canvas3d`](../reference/canvas-3d.md#canvas3d)

Returns the same [canvas](../reference/canvas-3d.md) each time.

---

[← Kinetic augment](kinetic.md) | [Index](../README.md) | [Keyboard →](keyboard.md)
