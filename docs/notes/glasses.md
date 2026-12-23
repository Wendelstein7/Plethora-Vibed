Overlay glasses draw on your screen and in the world. [The guide](../guide/glasses.md) explains how to use them.

They only work in a neural interface, and only the player who wears it can see the result.

## canvas
Returns the same [canvas](../reference/canvas-2d.md) each time.

```lua
local canvas = peripheral.wrap("back").canvas()
canvas.clear()
canvas.addText({ 10, 10 }, "Hello!")
```

## canvas3d
Returns the same [canvas](../reference/canvas-3d.md) each time.
