<!-- Generated from the code and src/docs/canvas-2d.md. Run ./gradlew generateDocs after changing either. -->

[Plethora: Vibed docs](../README.md) › [Reference](README.md) › 2D canvas

# 2D canvas

Everything which can be drawn on your screen, or in a [frame](../reference/canvas-3d.md#frame3d) in the world.
[The guide](../guide/glasses.md) explains the basics.

A canvas is always 512 wide and 288 high, with 0, 0 at the top left. It is stretched to fill the whole screen. Objects are
drawn in the order they were created, so later ones cover earlier ones.

There is a [limit](../guide/glasses.md#good-to-know) to how much can be on a canvas. Methods which would go over it
give the error "Too many objects on the canvas".

An object which has been removed cannot be used any more: its methods give the error "This object has been removed".

## Canvas2d

Returned by [`canvas`](../items/glasses.md#canvas). Groups and frames have the same methods to add objects.

Methods: [`addDot`](#canvas2dadddot), [`addGroup`](#canvas2daddgroup), [`addItem`](#canvas2dadditem), [`addLine`](#canvas2daddline), [`addLines`](#canvas2daddlines), [`addPolygon`](#canvas2daddpolygon), [`addRectangle`](#canvas2daddrectangle), [`addText`](#canvas2daddtext), [`addTriangle`](#canvas2daddtriangle), [`clear`](#canvas2dclear), [`getSize`](#canvas2dgetsize)

### Canvas2d.addRectangle

```lua
addRectangle(x: number, y: number, width: number, height: number[, colour: integer]): Rectangle2d
```

Create a new rectangle.

**Parameters**

- `x` (`number`): The position from left to right.
- `y` (`number`): The position from top to bottom.
- `width` (`number`): How wide it is.
- `height` (`number`): How high it is.
- `colour` (`integer`, optional): The [colour](../guide/glasses.md#colours), as `0xRRGGBBAA`. White by default.

**Returns** [`Rectangle2d`](../reference/canvas-2d.md#rectangle2d)

### Canvas2d.addLine

```lua
addLine(start: table, finish: table[, colour: integer[, thickness: number]]): Line2d
```

Create a new line.

**Parameters**

- `start` (`table`): Where the line starts, as `{ x, y }`.
- `finish` (`table`): Where the line ends, as `{ x, y }`.
- `colour` (`integer`, optional): The [colour](../guide/glasses.md#colours), as `0xRRGGBBAA`. White by default.
- `thickness` (`number`, optional): How thick the lines are. 1 by default.

**Returns** [`Line2d`](../reference/canvas-2d.md#line2d)

### Canvas2d.addDot

```lua
addDot(position: table[, colour: integer[, size: number]]): Dot2d
```

Create a new dot, which is a square centred on its position.

**Parameters**

- `position` (`table`): The position, as `{ x, y }` or `{ x = 1, y = 2 }`.
- `colour` (`integer`, optional): The [colour](../guide/glasses.md#colours), as `0xRRGGBBAA`. White by default.
- `size` (`number`, optional): How large it is. 1 by default.

**Returns** [`Dot2d`](../reference/canvas-2d.md#dot2d)

### Canvas2d.addText

```lua
addText(position: table, contents: string[, colour: integer[, size: number]]): Text2d
```

Create a new text object.

**Parameters**

- `position` (`table`): The position, as `{ x, y }` or `{ x = 1, y = 2 }`.
- `contents` (`string`): The text, of at most 512 characters.
- `colour` (`integer`, optional): The [colour](../guide/glasses.md#colours), as `0xRRGGBBAA`. White by default.
- `size` (`number`, optional): The scale of the text. At a size of 1, letters are 7 high.

**Returns** [`Text2d`](../reference/canvas-2d.md#text2d)

The text can contain new lines (`\n`), tabs (`\t`) and Minecraft's formatting codes, which start with `\167`:

```lua
local canvas = peripheral.wrap("back").canvas()
canvas.addText({ 10, 10 }, "\167cRed \167lbold\n\167rNormal")
```

### Canvas2d.addTriangle

```lua
addTriangle(p1: table, p2: table, p3: table[, colour: integer]): Triangle2d
```

Create a new triangle, composed of three points.

**Parameters**

- `p1` (`table`): The first point, as `{ x, y }`.
- `p2` (`table`): The second point.
- `p3` (`table`): The third point.
- `colour` (`integer`, optional): The [colour](../guide/glasses.md#colours), as `0xRRGGBBAA`. White by default.

**Returns** [`Triangle2d`](../reference/canvas-2d.md#triangle2d)

### Canvas2d.addPolygon

```lua
addPolygon(points...: table[, colour: integer]): Polygon2d
```

Create a new polygon, composed of many points.

**Parameters**

- `points` (`table`, repeated): Each point, as `{ x, y }`. There can be at most 255 of them.
- `colour` (`integer`, optional): The [colour](../guide/glasses.md#colours), as `0xRRGGBBAA`. White by default.

**Returns** [`Polygon2d`](../reference/canvas-2d.md#polygon2d)

This only works for shapes without corners that point inwards. A star, for example, looks wrong. Combine several polygons for other shapes.

```lua
local canvas = peripheral.wrap("back").canvas()
canvas.addPolygon({ 50, 10 }, { 90, 40 }, { 75, 90 }, { 25, 90 }, { 10, 40 }, 0xFF8800FF)
```

### Canvas2d.addLines

```lua
addLines(points...: table[, colour: integer[, thickness: number]]): Lines2d
```

Create lines between many points, and back to the first one.

**Parameters**

- `points` (`table`, repeated): Each point, as `{ x, y }`. There can be at most 255 of them.
- `colour` (`integer`, optional): The [colour](../guide/glasses.md#colours), as `0xRRGGBBAA`. White by default.
- `thickness` (`number`, optional): How thick the lines are. 1 by default.

**Returns** [`Lines2d`](../reference/canvas-2d.md#lines2d)

### Canvas2d.addItem

```lua
addItem(position: table, item: string[, scale: number]): Item2d
```

Create a new item icon.

**Parameters**

- `position` (`table`): The position, as `{ x, y }` or `{ x = 1, y = 2 }`.
- `item` (`string`): The name of an item, such as `"minecraft:diamond"`.
- `scale` (`number`, optional): How large it is, which has to be more than 0. 1 by default.

**Returns** [`Item2d`](../reference/canvas-2d.md#item2d)

### Canvas2d.addGroup

```lua
addGroup(position: table): Group2d
```

Create a new group, which moves everything in it.

**Parameters**

- `position` (`table`): The position, as `{ x, y }` or `{ x = 1, y = 2 }`.

**Returns** [`Group2d`](../reference/canvas-2d.md#group2d)

The positions of objects in a group are relative to the group. Moving a group moves everything in it, and removing it
removes everything in it.

```lua
local canvas = peripheral.wrap("back").canvas()
local window = canvas.addGroup({ 20, 20 })
window.addRectangle(0, 0, 100, 40, 0x000000A0)
window.addText({ 5, 5 }, "In a group")
window.setPosition(200, 100)
```

### Canvas2d.clear

```lua
clear()
```

Remove all objects from this group.

A canvas keeps its contents when the computer restarts, so most programs start with this.

### Canvas2d.getSize

```lua
getSize(): integer, integer
```

Get the width and height of this canvas.

**Returns** `integer`, `integer`

Always returns 512 and 288. Not available on groups.

## Group2d

Returned by [`addGroup`](#canvas2daddgroup). Has the methods of [Canvas2d](#canvas2d) to add objects.

Methods: [`addDot`](#canvas2dadddot), [`addGroup`](#canvas2daddgroup), [`addItem`](#canvas2dadditem), [`addLine`](#canvas2daddline), [`addLines`](#canvas2daddlines), [`addPolygon`](#canvas2daddpolygon), [`addRectangle`](#canvas2daddrectangle), [`addText`](#canvas2daddtext), [`addTriangle`](#canvas2daddtriangle), [`clear`](#canvas2dclear), [`getPosition`](#getposition), [`remove`](#remove), [`setPosition`](#setposition)

## Rectangle2d

Methods: [`getAlpha`](#getalpha), [`getColour`](#getcolour), [`getPosition`](#getposition), [`getSize`](#rectangle2dgetsize), [`remove`](#remove), [`setAlpha`](#setalpha), [`setColour`](#setcolour), [`setPosition`](#setposition), [`setSize`](#rectangle2dsetsize)

### Rectangle2d.setSize

```lua
setSize(width: number, height: number)
```

Set the size of this rectangle.

**Parameters**

- `width` (`number`): How wide it is.
- `height` (`number`): How high it is.

### Rectangle2d.getSize

```lua
getSize(): number, number
```

Get the width and height of this rectangle.

**Returns** `number`, `number`

## Line2d

The scale of a line is its thickness.

Methods: [`getAlpha`](#getalpha), [`getColour`](#getcolour), [`getPoint`](#getpoint), [`getScale`](#getscale), [`remove`](#remove), [`setAlpha`](#setalpha), [`setColour`](#setcolour), [`setPoint`](#setpoint), [`setScale`](#setscale)

## Lines2d

Lines between several points, and from the last one back to the first. The scale is the thickness of the lines.

Methods: [`getAlpha`](#getalpha), [`getColour`](#getcolour), [`getPoint`](#getpoint), [`getPointCount`](#getpointcount), [`getScale`](#getscale), [`insertPoint`](#insertpoint), [`remove`](#remove), [`removePoint`](#removepoint), [`setAlpha`](#setalpha), [`setColour`](#setcolour), [`setPoint`](#setpoint), [`setScale`](#setscale)

## Dot2d

A square. Its position is that of its centre, and its scale is its width.

Methods: [`getAlpha`](#getalpha), [`getColour`](#getcolour), [`getPosition`](#getposition), [`getScale`](#getscale), [`remove`](#remove), [`setAlpha`](#setalpha), [`setColour`](#setcolour), [`setPosition`](#setposition), [`setScale`](#setscale)

## Triangle2d

Methods: [`getAlpha`](#getalpha), [`getColour`](#getcolour), [`getPoint`](#getpoint), [`remove`](#remove), [`setAlpha`](#setalpha), [`setColour`](#setcolour), [`setPoint`](#setpoint)

## Polygon2d

Methods: [`getAlpha`](#getalpha), [`getColour`](#getcolour), [`getPoint`](#getpoint), [`getPointCount`](#getpointcount), [`insertPoint`](#insertpoint), [`remove`](#remove), [`removePoint`](#removepoint), [`setAlpha`](#setalpha), [`setColour`](#setcolour), [`setPoint`](#setpoint)

## Text2d

Methods: [`getAlpha`](#getalpha), [`getColour`](#getcolour), [`getLineHeight`](#text2dgetlineheight), [`getPosition`](#getposition), [`getScale`](#getscale), [`getText`](#text2dgettext), [`hasShadow`](#text2dhasshadow), [`remove`](#remove), [`setAlpha`](#setalpha), [`setColour`](#setcolour), [`setLineHeight`](#text2dsetlineheight), [`setPosition`](#setposition), [`setScale`](#setscale), [`setShadow`](#text2dsetshadow), [`setText`](#text2dsettext)

### Text2d.getText

```lua
getText(): string
```

Get the text of this object.

**Returns** `string`

### Text2d.setText

```lua
setText(contents: string)
```

Set the text of this object.

**Parameters**

- `contents` (`string`): The text, of at most 512 characters. See [`addText`](#canvas2daddtext).

### Text2d.hasShadow

```lua
hasShadow(): boolean
```

Check whether the text has a shadow.

**Returns** `boolean`

### Text2d.setShadow

```lua
setShadow(shadow: boolean)
```

Set whether the text has a shadow.

**Parameters**

- `shadow` (`boolean`): Whether the text has a shadow, which makes it easier to read.

### Text2d.getLineHeight

```lua
getLineHeight(): integer
```

Get the distance between two lines of text.

**Returns** `integer`

This is 9 by default.

### Text2d.setLineHeight

```lua
setLineHeight(height: integer)
```

Set the distance between two lines of text.

**Parameters**

- `height` (`integer`): How high it is.

## Item2d

At a scale of 1, an item is 16 wide and 16 high.

Methods: [`getItem`](#item2dgetitem), [`getPosition`](#getposition), [`getScale`](#getscale), [`remove`](#remove), [`setItem`](#item2dsetitem), [`setPosition`](#setposition), [`setScale`](#setscale)

### Item2d.getItem

```lua
getItem(): string
```

Get the name of the item which is shown.

**Returns** `string`

### Item2d.setItem

```lua
setItem(item: string)
```

Set the item to show.

**Parameters**

- `item` (`string`): The name of an item, such as `"minecraft:diamond"`.

Gives the error "Unknown item" if there is no item with that name.

## Methods of several objects

The section of each object shows which of these methods it has.

### remove

```lua
remove()
```

Remove this object, and everything in it, from the canvas.

Does not return anything. Using the object afterwards is an error.

### getPosition

```lua
getPosition(): number, number
```

Get the position of this object.

**Returns** `number`, `number`

Returns the X and Y position.

### setPosition

```lua
setPosition(x: number, y: number)
```

Set the position of this object.

**Parameters**

- `x` (`number`): The position from left to right.
- `y` (`number`): The position from top to bottom.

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

```lua
local canvas = peripheral.wrap("back").canvas()
local dot = canvas.addDot({ 100, 100 }, 0xFF0000FF, 10)
dot.setColour(0x00FF0080) -- Translucent green
dot.setColour(0, 0, 255) -- Blue, and still translucent
```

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

Gives the error "Scale must be > 0" if it is not.

### getPoint

```lua
getPoint(index: integer): number, number
```

Get the position of one of the points.

**Parameters**

- `index` (`integer`): The number of the point, starting at 1.

**Returns** `number`, `number`

Returns the X and Y position of the point.

### setPoint

```lua
setPoint(index: integer, x: number, y: number)
```

Move one of the points.

**Parameters**

- `index` (`integer`): The number of the point, starting at 1.
- `x` (`number`): The position from left to right.
- `y` (`number`): The position from top to bottom.

### getPointCount

```lua
getPointCount(): integer
```

Get the number of points.

**Returns** `integer`

### insertPoint

```lua
insertPoint([index: integer, ]x: number, y: number)
```

Add a point, at the end unless an index is given.

**Parameters**

- `index` (`integer`, optional): Where to insert the point. It goes before the one which is there now.
- `x` (`number`): The position from left to right.
- `y` (`number`): The position from top to bottom.

Gives the error "Too many vertices" if there are already 255 points.

### removePoint

```lua
removePoint(index: integer)
```

Remove one of the points.

**Parameters**

- `index` (`integer`): The number of the point, starting at 1.

---

[← Methods of all modules](modules.md) | [Index](../README.md) | [3D canvas →](canvas-3d.md)
