> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [Reference](../../docs/reference/README.md).

Descriptions of parameters which mean the same thing everywhere. Those of a single method are described along with the
method itself.

## Everywhere
- `colour`: The [colour](../../docs/guide/glasses.md#colours), as `0xRRGGBBAA`. White by default.
- `size`: How large it is. 1 by default.
- `scale`: How large it is, which has to be more than 0. 1 by default.
- `thickness`: How thick the lines are. 1 by default.
- `item`: The name of an item, such as `"minecraft:diamond"`.
- `slot`: The number of the slot, starting at 1.
- `limit`: The largest number of items to move. The whole stack by default.
- `yaw`: The [horizontal direction](../../docs/guide/scanner-and-sensor.md#directions) in degrees: 0 is south, 90 is west, 180 is north and -90 is east.
- `pitch`: The [vertical direction](../../docs/guide/scanner-and-sensor.md#directions) in degrees: -90 is up, 0 is straight ahead and 90 is down.
- `side`: A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.
- `index`: The number of the point, starting at 1.
- `width`: How wide it is.
- `height`: How high it is.
- `depth`: How deep it is, from north to south.

## canvas-2d
- `x`: The position from left to right.
- `y`: The position from top to bottom.
- `position`: The position, as `{ x, y }` or `{ x = 1, y = 2 }`.

## canvas-3d
- `x`: The position from west to east.
- `y`: The position from bottom to top.
- `z`: The position from north to south.
- `position`: The position, as `{ x, y, z }` or `{ x = 1, y = 2, z = 3 }`.
