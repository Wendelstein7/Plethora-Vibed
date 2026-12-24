> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [Overlay glasses](../../docs/items/glasses.md).

Overlay glasses draw on your screen and in the world. [The guide](../../docs/guide/glasses.md) explains how to use them.

## Features
- The [2D canvas](../../docs/reference/canvas-2d.md) is for things on your screen, such as text, bars and items.
- The [3D canvas](../../docs/reference/canvas-3d.md) is for things in the world, such as boxes around blocks, also through walls.
- Only the player who wears them can see the result.

![A clock at the top of the screen](../../docs/images/pages/glasses.png)

## Crafting

## Where it fits
Glasses only work in a neural interface.

## Example
Shows the time at the top of your screen, as in the picture above.

[clock.lua](../../docs/examples/clock.lua)

More programs with glasses: [ore finder](../../docs/examples/README.md#ore-finder), [radar](../../docs/examples/README.md#radar) and
[status display](../../docs/examples/README.md#status-display).

## Lua methods
The [methods of all modules](../../docs/reference/modules.md) are available as well.

## canvas
Returns the same [canvas](../../docs/reference/canvas-2d.md) each time.

```lua
local canvas = peripheral.wrap("back").canvas()
canvas.clear()
canvas.addText({ 10, 10 }, "Hello!")
```

## canvas3d
Returns the same [canvas](../../docs/reference/canvas-3d.md) each time.
