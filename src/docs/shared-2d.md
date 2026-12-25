> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [2D canvas](../../docs/reference/canvas-2d.md).

## remove
Does not return anything. Using the object afterwards is an error.

## getPosition
Returns the X and Y position.

## setPosition

## getColour
`getColor` does the same.

## setColour
- `colour`: The new [colour](../../docs/guide/glasses.md#colours), as `0xRRGGBBAA`.
- `r`: How much red, from 0 to 255.
- `g`: How much green, from 0 to 255.
- `b`: How much blue, from 0 to 255.
- `alpha`: The opacity, from 0 (invisible) to 255. Stays the same if you leave it out.

`setColor` does the same.

```lua
local canvas = peripheral.wrap("back").canvas()
local dot = canvas.addDot({ 100, 100 }, 0xFF0000FF, 10)
dot.setColour(0x00FF0080) -- Translucent green
dot.setColour(0, 0, 255) -- Blue, and still translucent
```

## getAlpha

## setAlpha
- `alpha`: The opacity, from 0 (invisible) to 255.

## getScale

## setScale
- `scale`: The new scale, which has to be more than 0.

Gives the error "Scale must be > 0" if it is not.

## getPoint
Returns the X and Y position of the point.

## setPoint

## getPointCount

## insertPoint
- `index`: Where to insert the point. It goes before the one which is there now.

Gives the error "Too many vertices" if there are already 255 points.

## removePoint
