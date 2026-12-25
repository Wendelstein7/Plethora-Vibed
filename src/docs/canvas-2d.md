> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [2D canvas](../../docs/reference/canvas-2d.md).

Everything which can be drawn on your screen, or in a [frame](../../docs/reference/canvas-3d.md#frame3d) in the world.
[The guide](../../docs/guide/glasses.md) explains the basics.

A canvas is always 512 wide and 288 high, with 0, 0 at the top left. It is stretched to fill the whole screen. Objects are
drawn in the order they were created, so later ones cover earlier ones.

There is a [limit](../../docs/guide/glasses.md#good-to-know) to how much can be on a canvas. Methods which would go over it
give the error "Too many objects on the canvas".

An object which has been removed cannot be used any more: its methods give the error "This object has been removed".

## Canvas2d
Returned by [`canvas`](../../docs/items/glasses.md#canvas). Groups and frames have the same methods to add objects.

## Canvas2d.addRectangle

## Canvas2d.addLine
- `start`: Where the line starts, as `{ x, y }`.
- `finish`: Where the line ends, as `{ x, y }`.

## Canvas2d.addDot

## Canvas2d.addText
- `contents`: The text, of at most 512 characters.
- `size`: The scale of the text. At a size of 1, letters are 7 high.

The text can contain new lines (`\n`), tabs (`\t`) and Minecraft's formatting codes, which start with `\167`:

```lua
local canvas = peripheral.wrap("back").canvas()
canvas.addText({ 10, 10 }, "\167cRed \167lbold\n\167rNormal")
```

## Canvas2d.addTriangle
- `p1`: The first point, as `{ x, y }`.
- `p2`: The second point.
- `p3`: The third point.

## Canvas2d.addPolygon
- `points`: Each point, as `{ x, y }`. There can be at most 255 of them.

This only works for shapes without corners that point inwards. A star, for example, looks wrong. Combine several polygons for other shapes.

```lua
local canvas = peripheral.wrap("back").canvas()
canvas.addPolygon({ 50, 10 }, { 90, 40 }, { 75, 90 }, { 25, 90 }, { 10, 40 }, 0xFF8800FF)
```

## Canvas2d.addLines
- `points`: Each point, as `{ x, y }`. There can be at most 255 of them.

## Canvas2d.addItem

## Canvas2d.addGroup
The positions of objects in a group are relative to the group. Moving a group moves everything in it, and removing it
removes everything in it.

```lua
local canvas = peripheral.wrap("back").canvas()
local window = canvas.addGroup({ 20, 20 })
window.addRectangle(0, 0, 100, 40, 0x000000A0)
window.addText({ 5, 5 }, "In a group")
window.setPosition(200, 100)
```

## Canvas2d.clear
A canvas keeps its contents when the computer restarts, so most programs start with this.

## Canvas2d.getSize
Always returns 512 and 288. Not available on groups.

## Group2d
Returned by [`addGroup`](#canvas2daddgroup). Has the methods of [Canvas2d](#canvas2d) to add objects.

## Rectangle2d

## Rectangle2d.setSize

## Rectangle2d.getSize

## Line2d
The scale of a line is its thickness.

## Lines2d
Lines between several points, and from the last one back to the first. The scale is the thickness of the lines.

## Dot2d
A square. Its position is that of its centre, and its scale is its width.

## Triangle2d

## Polygon2d

## Text2d

## Text2d.getText

## Text2d.setText
- `contents`: The text, of at most 512 characters. See [`addText`](#canvas2daddtext).

## Text2d.hasShadow

## Text2d.setShadow
- `shadow`: Whether the text has a shadow, which makes it easier to read.

## Text2d.getLineHeight
This is 9 by default.

## Text2d.setLineHeight

## Item2d
At a scale of 1, an item is 16 wide and 16 high.

## Item2d.getItem

## Item2d.setItem
Gives the error "Unknown item" if there is no item with that name.
