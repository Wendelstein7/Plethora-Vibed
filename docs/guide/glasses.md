[Plethora: Vibed docs](../README.md) › [Guides](README.md) › Drawing with glasses

# Drawing with glasses

With [overlay glasses](../items/glasses.md) in your [neural interface](../guide/neural-interface.md), programs can draw on your
screen and in the world. Only you can see it.

![A list of ores on the screen, and boxes around ores in the world](../images/ore_xray.png)

## On your screen

The [2D canvas](../reference/canvas-2d.md) is 512 wide and 288 high, no matter the size of your screen. The position 0, 0 is at
the top left.

```lua
local canvas = peripheral.wrap("back").canvas()
canvas.clear()

canvas.addRectangle(10, 10, 104, 14, 0x000000A0)
local bar = canvas.addRectangle(12, 12, 50, 10, 0xFF3030FF)
local text = canvas.addText({ 14, 13 }, "Half full")
```

Every method that adds something returns an **object**. Keep it to change it later, which is much better than clearing
the canvas and drawing everything again:

```lua
local canvas = peripheral.wrap("back").canvas()
canvas.clear()
local clock = canvas.addText({ 10, 10 }, "")

while true do
  clock.setText(textutils.formatTime(os.time(), true))
  sleep(0.5)
end
```

## Colours

Colours are a single number: `0xRRGGBBAA`. It has two hexadecimal digits each for red, green, blue and alpha.

| Colour | Number |
| --- | --- |
| Red | `0xFF0000FF` |
| Green | `0x00FF00FF` |
| White | `0xFFFFFFFF` |
| Half transparent black | `0x00000080` |

> [!WARNING]
> **Always write all eight digits.** `0xFF0000` is not red. It means the same as `0x00FF0000`: green with an alpha of 0, so
> you see nothing.

## Groups

Put things that belong together in a [group](../reference/canvas-2d.md#canvas2daddgroup). Positions in a group are relative to
it, so you can move all of it at once:

```lua
local canvas = peripheral.wrap("back").canvas()
local window = canvas.addGroup({ 380, 20 })
window.addRectangle(0, 0, 120, 30, 0x202020C0)
window.addItem({ 4, 7 }, "minecraft:clock")
window.addText({ 26, 11 }, "My window")
window.setPosition(380, 200)
```

## In the world

The [3D canvas](../reference/canvas-3d.md) works with **origins**. An origin stays at a fixed place in the world, and
everything you add to it is relative to that place. Sizes are in blocks.

```lua
local canvas = peripheral.wrap("back").canvas3d()
canvas.clear()

-- An origin at your eyes, and a box two blocks to the south of it
local origin = canvas.create()
local box = origin.addBox(-0.5, -0.5, 2, 1, 1, 1, 0x00FFFF60)
```

### Seeing through walls

Objects are normally hidden by the blocks in front of them. Turn that off with
[`setDepthTested`](../reference/canvas-3d.md#setdepthtested):

```lua
local origin = peripheral.wrap("back").canvas3d().create()
local box = origin.addBox(0, 0, 5)
box.setDepthTested(false)
```

### Marking blocks

A scanner gives positions relative to the block your eyes are in, while an origin is exactly at your eyes. So move
the origin to the corner of that block. [`getMetaOwner().withinBlock`](../items/introspection.md#getmetaowner)
tells you how far your eyes are from that corner:

```lua
local neuralInterface = peripheral.wrap("back")
local origin = neuralInterface.canvas3d().create()

local eyes = neuralInterface.getMetaOwner().withinBlock
origin.recenter(-eyes.x, -eyes.y, -eyes.z)

for _, block in ipairs(neuralInterface.scan()) do
  if block.name == "minecraft:chest" then
    local box = origin.addBox(block.x, block.y, block.z, 0xFFAA0060)
    box.setDepthTested(false)
  end
end
```

### Text in the world

Add a [frame](../reference/canvas-3d.md#frame3d) to use the objects of the 2D canvas in the world. A frame always faces you,
unless you set a rotation.

```lua
local origin = peripheral.wrap("back").canvas3d().create()
local frame = origin.addFrame({ 0, 1, 4 })
frame.addText({ 0, 0 }, "Hello world", 0xFFFFFFFF, 3)
```

## Good to know

- Changing objects does not take a tick, so you can change hundreds of them at once. You see the result in the next tick.
- Clear the canvas when your program starts, because it still has everything from the last time.
- There can be at most 10,000 objects on your screen and in the world together. Adding more gives an error, until you
  remove some. The owner of a server can change this limit in `config/plethora.hocon`.
- A long text counts as more than one object: one extra for every 16 characters. A polygon counts one extra for every 16
  points. A frame counts as 50 objects.
- Thousands of objects can lower your frame rate, mostly boxes, items and text. Lots of rectangles and dots are fine.

---

[← Using a neural interface](neural-interface.md) | [Index](../README.md) | [Energy →](energy.md)
