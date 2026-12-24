<!-- Generated from the code and src/docs/canvas-3d.md. Run ./gradlew generateDocs after changing either. -->

[Plethora: Vibed docs](../README.md) › [Reference](README.md) › 3D canvas

# 3D canvas

Everything which can be drawn in the world. [The guide](../guide/glasses.md) explains the basics.

Sizes and positions are in blocks. Objects are put in an [origin](#origin3d), and their positions are relative to it.

## Canvas3d

Returned by [`canvas3d`](../items/glasses.md#canvas3d).

Methods: [`clear`](#canvas3dclear), [`create`](#canvas3dcreate)

### Canvas3d.create

```lua
create([offset: table]): Origin3d
```

Create a new origin to put 3D objects in, relative to your current position.

**Parameters**

- `offset` (`table`, optional): Where to put the origin relative to your eyes, as `{ x, y, z }`. Exactly at your eyes by default.

**Returns** [`Origin3d`](../reference/canvas-3d.md#origin3d)

The origin stays where it is when you walk away. Use [`recenter`](#origin3drecenter) to move it.

### Canvas3d.clear

```lua
clear()
```

Remove all objects from this group.

A canvas keeps its contents when the computer restarts, so most programs start with this.

## Origin3d

Returned by [`create`](#canvas3dcreate). It is only visible in the dimension it was created in, and if it is closer than
your render distance.

Methods: [`addBox`](#origin3daddbox), [`addFrame`](#origin3daddframe), [`addItem`](#origin3dadditem), [`clear`](#origin3dclear), [`recenter`](#origin3drecenter), [`remove`](#origin3dremove)

### Origin3d.addBox

```lua
addBox(x: number, y: number, z: number[, width: number, height: number, depth: number][, colour: integer]): Box3d
```

Create a new box.

**Parameters**

- `x` (`number`): The position of the western side.
- `y` (`number`): The position of the bottom.
- `z` (`number`): The position of the northern side.
- `width` (`number`, optional): The size from west to east. 1 by default.
- `height` (`number`, optional): The size from bottom to top. 1 by default.
- `depth` (`number`, optional): The size from north to south. 1 by default.
- `colour` (`integer`, optional): The [colour](../guide/glasses.md#colours), as `0xRRGGBBAA`. White by default.

**Returns** [`Box3d`](../reference/canvas-3d.md#box3d)

The size can be left out, while still giving a colour:

```lua
local origin = peripheral.wrap("back").canvas3d().create()
origin.addBox(2, 0, 0, 0xFF000080) -- A red cube
origin.addBox(4, 0, 0, 0.5, 2, 0.5, 0x00FF0080) -- A green pole
```

### Origin3d.addItem

```lua
addItem(position: table, item: string[, scale: number]): Item3d
```

Create a new item model.

**Parameters**

- `position` (`table`): The position, as `{ x, y, z }` or `{ x = 1, y = 2, z = 3 }`.
- `item` (`string`): The name of an item, such as `"minecraft:diamond"`.
- `scale` (`number`, optional): How large it is, which has to be more than 0. 1 by default.

**Returns** [`Item3d`](../reference/canvas-3d.md#item3d)

### Origin3d.addFrame

```lua
addFrame(position: table): Frame3d
```

Create a new frame, which shows 2D objects in the world.

**Parameters**

- `position` (`table`): The position, as `{ x, y, z }` or `{ x = 1, y = 2, z = 3 }`.

**Returns** [`Frame3d`](../reference/canvas-3d.md#frame3d)

### Origin3d.recenter

```lua
recenter([offsetX: number, offsetY: number, offsetZ: number])
```

Move this origin to your current position, plus an offset.

**Parameters**

- `offsetX` (`number`, optional): How far to the east of your eyes. 0 by default.
- `offsetY` (`number`, optional): How far above your eyes. 0 by default.
- `offsetZ` (`number`, optional): How far to the south of your eyes. 0 by default.

Call this again and again to keep things around you while you walk.

### Origin3d.remove

```lua
remove()
```

Remove this object, and everything in it, from the canvas.

### Origin3d.clear

```lua
clear()
```

Remove all objects from this group.

## Box3d

Methods: [`getAlpha`](#getalpha), [`getColour`](#getcolour), [`getPosition`](#getposition), [`getSize`](#box3dgetsize), [`isDepthTested`](#isdepthtested), [`remove`](#remove), [`setAlpha`](#setalpha), [`setColour`](#setcolour), [`setDepthTested`](#setdepthtested), [`setPosition`](#setposition), [`setSize`](#box3dsetsize)

### Box3d.getSize

```lua
getSize(): number, number, number
```

Get the width, height and depth of this box.

**Returns** `number`, `number`, `number`

### Box3d.setSize

```lua
setSize(width: number, height: number, depth: number)
```

Set the size of this box.

**Parameters**

- `width` (`number`): How wide it is.
- `height` (`number`): How high it is.
- `depth` (`number`): How deep it is, from north to south.

## Item3d

Methods: [`getItem`](#item3dgetitem), [`getPosition`](#getposition), [`getRotation`](#getrotation), [`getScale`](#getscale), [`isDepthTested`](#isdepthtested), [`remove`](#remove), [`setDepthTested`](#setdepthtested), [`setItem`](#item3dsetitem), [`setPosition`](#setposition), [`setRotation`](#setrotation), [`setScale`](#setscale)

### Item3d.getItem

```lua
getItem(): string
```

Get the name of the item which is shown.

**Returns** `string`

### Item3d.setItem

```lua
setItem(item: string)
```

Set the item to show.

**Parameters**

- `item` (`string`): The name of an item, such as `"minecraft:diamond"`.

Errors with "Unknown item" if there is no item with that name.

## Frame3d

A frame is a [2D canvas](../reference/canvas-2d.md) in the world, on which you can use all of its objects. 64 units are one
block, so it is 8 blocks wide and 4.5 blocks high. Its position is that of its top left corner.

By default it always faces the player, which is useful for text:

```lua
local origin = peripheral.wrap("back").canvas3d().create()
local frame = origin.addFrame({ 0, 1, 3 })
frame.setDepthTested(false)
frame.addText({ 0, 0 }, "Look at me", 0xFFFF00FF, 2)
```

Methods: [`getPosition`](#getposition), [`getRotation`](#getrotation), [`isDepthTested`](#isdepthtested), [`remove`](#remove), [`setDepthTested`](#setdepthtested), [`setPosition`](#setposition), [`setRotation`](#setrotation)

## Methods of several objects

Each object above lists which of these it has.

### remove

```lua
remove()
```

Remove this object, and everything in it, from the canvas.

Does not return anything. Using the object afterwards is an error.

### getPosition

```lua
getPosition(): number, number, number
```

Get the position of this object.

**Returns** `number`, `number`, `number`

Returns the X, Y and Z position.

### setPosition

```lua
setPosition(x: number, y: number, z: number)
```

Set the position of this object.

**Parameters**

- `x` (`number`): The position from west to east.
- `y` (`number`): The position from bottom to top.
- `z` (`number`): The position from north to south.

### isDepthTested

```lua
isDepthTested(): boolean
```

Get whether this object is hidden by the blocks in front of it.

**Returns** `boolean`

This is `true` by default.

### setDepthTested

```lua
setDepthTested(depthTested: boolean)
```

Set whether this object is hidden by the blocks in front of it. If not, it is visible through walls.

**Parameters**

- `depthTested` (`boolean`): `true` to hide the object behind blocks, or `false` to see it through walls.

### getRotation

```lua
getRotation(): number|nil, number|nil, number|nil
```

Get the rotation of this object in degrees, or nil if it always faces the player.

**Returns** `number` or `nil`, `number` or `nil`, `number` or `nil`

### setRotation

```lua
setRotation([x: number, y: number, z: number])
```

Set the rotation of this object in degrees. Without arguments it always faces the player.

**Parameters**

- `x` (`number`, optional): The rotation around the X axis.
- `y` (`number`, optional): The rotation around the Y axis. This turns it to the left or right.
- `z` (`number`, optional): The rotation around the Z axis.

### getColour

```lua
getColour(): integer
```

Get the colour of this object.

**Returns** `integer`

`getColor` does the same.

### setColour

```lua
setColour(colour: integer)
setColour(r: integer, g: integer, b: integer[, alpha: integer])
```

Set the colour of this object.

**Parameters**

- `colour` (`integer`): The new [colour](../guide/glasses.md#colours), as `0xRRGGBBAA`.
- `r` (`integer`): How much red, from 0 to 255.
- `g` (`integer`): How much green, from 0 to 255.
- `b` (`integer`): How much blue, from 0 to 255.
- `alpha` (`integer`, optional): The opacity, from 0 (invisible) to 255. Stays the same if you leave it out.

`setColor` does the same.

### getAlpha

```lua
getAlpha(): integer
```

Get the alpha (opacity) of this object.

**Returns** `integer`

### setAlpha

```lua
setAlpha(alpha: integer)
```

Set the alpha (opacity) of this object, leaving the rest of its colour as it is.

**Parameters**

- `alpha` (`integer`): The opacity, from 0 (invisible) to 255.

### getScale

```lua
getScale(): number
```

Get the scale of this object, or the thickness of a line.

**Returns** `number`

### setScale

```lua
setScale(scale: number)
```

Set the scale of this object, or the thickness of a line.

**Parameters**

- `scale` (`number`): The new scale, which has to be more than 0.

Errors with "Scale must be > 0" if it is not.

---

[← 2D canvas](canvas-2d.md) | [Index](../README.md) | [Furnaces, brewing stands and signs →](blocks.md)
