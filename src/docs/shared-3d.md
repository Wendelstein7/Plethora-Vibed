> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [3D canvas](../../docs/reference/canvas-3d.md).

## remove
Does not return anything. Using the object afterwards is an error.

## getPosition
Returns the X, Y and Z position.

## setPosition

## isDepthTested
This is `true` by default.

## setDepthTested
- `depthTested`: `true` to hide the object behind blocks, or `false` to see it through walls.

## getRotation

## setRotation
- `x`: The rotation around the X axis.
- `y`: The rotation around the Y axis. This turns it to the left or right.
- `z`: The rotation around the Z axis.

## getColour
`getColor` does the same.

## setColour
- `colour`: The new [colour](../../docs/guide/glasses.md#colours), as `0xRRGGBBAA`.
- `r`: How much red, from 0 to 255.
- `g`: How much green, from 0 to 255.
- `b`: How much blue, from 0 to 255.
- `alpha`: The opacity, from 0 (invisible) to 255. Stays the same if you leave it out.

`setColor` does the same.

## getAlpha

## setAlpha
- `alpha`: The opacity, from 0 (invisible) to 255.

## getScale

## setScale
- `scale`: The new scale, which has to be more than 0.

Errors with "Scale must be > 0" if it is not.
