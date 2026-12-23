---
title: Overlay glasses
description: Draw on your screen and in the world.
---

<!-- Generated from the code and docs/notes. Run ./gradlew generateDocs after changing either. -->

# Overlay glasses

Overlay glasses draw on your screen and in the world. [The guide](../guide/glasses.md) explains how to use them.

They only work in a neural interface, and only the player who wears it can see the result.

## canvas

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

## canvas3d

```lua
canvas3d(): Canvas3d
```

Get the 3D canvas, which is drawn in the world.

**Returns** [`Canvas3d`](../reference/canvas-3d.md#canvas3d)

Returns the same [canvas](../reference/canvas-3d.md) each time.
