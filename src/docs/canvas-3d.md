> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [3D canvas](../../docs/reference/canvas-3d.md).

Everything which can be drawn in the world. [The guide](../../docs/guide/glasses.md) explains the basics.

Sizes and positions are in blocks. Objects are put in an [origin](#origin3d), and their positions are relative to it.

## Canvas3d
Returned by [`canvas3d`](../../docs/items/glasses.md#canvas3d).

## Canvas3d.create
- `offset`: Where to put the origin relative to your eyes, as `{ x, y, z }`. Exactly at your eyes by default.

The origin stays where it is when you walk away. Use [`recenter`](#origin3drecenter) to move it.

## Canvas3d.clear
A canvas keeps its contents when the computer restarts, so most programs start with this.

## Origin3d
Returned by [`create`](#canvas3dcreate). You only see it in the dimension where you created it or last used
[`recenter`](#origin3drecenter), and only within your render distance.

## Origin3d.addBox
- `x`: The position of the western side.
- `y`: The position of the bottom.
- `z`: The position of the northern side.
- `width`: The size from west to east. 1 by default.
- `height`: The size from bottom to top. 1 by default.
- `depth`: The size from north to south. 1 by default.

The size can be left out, while still giving a colour:

```lua
local origin = peripheral.wrap("back").canvas3d().create()
origin.addBox(2, 0, 0, 0xFF000080) -- A red cube
origin.addBox(4, 0, 0, 0.5, 2, 0.5, 0x00FF0080) -- A green pole
```

## Origin3d.addItem

## Origin3d.addFrame

## Origin3d.recenter
- `offsetX`: How far to the east of your eyes. 0 by default.
- `offsetY`: How far above your eyes. 0 by default.
- `offsetZ`: How far to the south of your eyes. 0 by default.

Call this again and again to keep things around you while you walk.

## Origin3d.remove

## Origin3d.clear

## Box3d

## Box3d.getSize

## Box3d.setSize

## Item3d

## Item3d.getItem

## Item3d.setItem
Gives the error "Unknown item" if there is no item with that name.

## Frame3d
A frame is a [2D canvas](../../docs/reference/canvas-2d.md) in the world, on which you can use all of its objects. 64 units are one
block, so it is 8 blocks wide and 4.5 blocks high. Its position is that of its top left corner.

By default it always faces the player, which is useful for text:

```lua
local origin = peripheral.wrap("back").canvas3d().create()
local frame = origin.addFrame({ 0, 1, 3 })
frame.setDepthTested(false)
frame.addText({ 0, 0 }, "Look at me", 0xFFFF00FF, 2)
```
