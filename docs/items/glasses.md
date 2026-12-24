---
title: Overlay glasses
description: Draw on your screen and in the world.
---

<!-- Generated from the code and docs/notes. Run ./gradlew generateDocs after changing either. -->

# Overlay glasses

![Overlay glasses](../public/images/items/module_glasses.png)

Overlay glasses draw on your screen and in the world. [The guide](../guide/glasses.md) explains how to use them.

## Features

| | |
| --- | --- |
| Name of the item | `plethora:module_glasses` |
| Name of the module | `plethora:glasses` |
| Stacks up to | 16 |

- The [2D canvas](../reference/canvas-2d.md) is for things on your screen, such as text, bars and items.
- The [3D canvas](../reference/canvas-3d.md) is for things in the world, such as boxes around blocks, also through walls.
- Only the player who wears them can see the result.

![A clock at the top of the screen](../public/images/pages/glasses.png)

## Crafting

![Recipe: Wireless Modem, Iron Ingot, Advanced Monitor, Iron Helmet](../public/images/recipes/module_glasses.png)

| | | |
| :---: | :---: | :---: |
| Wireless Modem | Iron Ingot | Wireless Modem |
| Advanced Monitor | Advanced Monitor | Advanced Monitor |
| Iron Ingot | Iron Helmet | Iron Ingot |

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
local canvas = peripheral.wrap("back").canvas()
canvas.clear()

local clock = canvas.addGroup({ 226, 6 })
clock.addRectangle(0, 0, 60, 20, 0x101010C0)
local text = clock.addText({ 8, 4 }, "", 0xFFFFFFFF)
clock.addRectangle(4, 15, 52, 2, 0x404040FF)
local bar = clock.addRectangle(4, 15, 0, 2, 0xFFC020FF)

while true do
  local time = os.time() -- From 0 to 24
  local isDay = time >= 6 and time < 18.5
  text.setText(textutils.formatTime(time, true))
  text.setColour(isDay and 0xFFFFFFFF or 0x8090FFFF)
  bar.setSize(isDay and 52 * (18.5 - time) / 12.5 or 0, 2)
  sleep(0.5)
end
```

[Download this program](../examples/clock.lua)

More programs with glasses: [ore finder](../guide/examples.md#ore-finder), [radar](../guide/examples.md#radar) and
[status display](../guide/examples.md#status-display).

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
