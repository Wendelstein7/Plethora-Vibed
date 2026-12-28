<!-- Generated from the code and src/docs/scanner.md. Run ./gradlew generateDocs after changing either. -->

[Plethora: Vibed docs](../README.md) › [Items and blocks](README.md) › Block scanner

# Block scanner

<img src="../images/items/module_scanner.png" alt="Block scanner" width="96">

The block scanner looks at the blocks around you. See [the guide](../guide/scanner-and-sensor.md) for how positions work.

## Features

| Name of the item | Name of the module | Stacks up to |
| --- | --- | --- |
| `plethora:module_scanner` | `plethora:scanner` | 16 |

- It reaches 8 blocks in every direction. [Upgrading](../guide/scanner-and-sensor.md#upgrades) it increases this to at most 16.
- **Hold it in either hand** to see nearby ores through walls, without any computer. Each ore has its own colour, which
  you can change with Mod Menu, or in `config/plethora.hocon`.

![Coloured lights show ores through the ground, while holding a scanner](../images/pages/scanner.png)

## Crafting

![Recipe: Eye of Ender, Dirt, Iron Ingot, Observer](../images/recipes/module_scanner.png)

The rows of the crafting grid, from top to bottom:

1. Eye of Ender, Dirt, Eye of Ender
2. Iron Ingot, Observer, Iron Ingot
3. Iron Ingot, Iron Ingot, Iron Ingot

![Recipe: Block scanner, Nether Star, Netherite Ingot](../images/recipes/scanner_module_upgrade.png)

Anywhere in the crafting grid:

- Block scanner
- Nether Star
- Netherite Ingot

The second recipe increases the level of the scanner by one, until it reaches 16 blocks.

## Where it fits

| Place | Slot | What it adds |
| --- | --- | --- |
| [Manipulator](../items/manipulator-mark-1.md) | Any slot | [`getBlockMeta`](#getblockmeta), [`scan`](#scan) |
| [Neural interface](../items/neural-interface.md) | Any of the five module slots | [`getBlockMeta`](#getblockmeta), [`scan`](#scan) |
| Turtle | Left or right upgrade | [`getBlockMeta`](#getblockmeta), [`scan`](#scan) |
| Pocket computer | Back or top upgrade | [`getBlockMeta`](#getblockmeta), [`scan`](#scan) |

Turtles and pocket computers cannot hold a scanner with a higher level.

## Example

Tells you how to get to the nearest ore. This works wherever the scanner is.

```lua
-- Tells you where the nearest ore is.
-- Needs a block scanner, in anything it fits in.

-- Look for the scanner in a manipulator, then in a turtle or pocket computer, and then in a neural interface
local scanner = peripheral.find("manipulator") or peripheral.find("plethora:scanner") or peripheral.wrap("back")
if not scanner or not scanner.scan then error("This program needs a block scanner", 0) end

-- The best ore until now, and how far away it is. Both are nil until we find the first one.
local nearest, distance

-- scan() returns a list of all blocks nearby. Go through all of them, and remember the nearest ore.
for _, block in ipairs(scanner.scan()) do
  -- x, y and z tell how far away the block is, and can be below 0. math.abs removes the minus sign.
  -- Together, they are the number of steps to get there, as you cannot dig diagonally.
  local steps = math.abs(block.x) + math.abs(block.y) + math.abs(block.z)
  -- The name of an ore ends with "_ore", such as "minecraft:iron_ore". The $ means: the end of the name.
  if block.name:find("_ore$") and (not nearest or steps < distance) then
    nearest, distance = block, steps
  end
end

if nearest then
  print("Found " .. nearest.name)
  -- x is above 0 to the east, y is above 0 when it is higher, and z is above 0 to the south.
  -- If a number is 0, you do not have to move in that direction.
  if nearest.x ~= 0 then print(math.abs(nearest.x) .. (nearest.x > 0 and " east" or " west")) end
  if nearest.y ~= 0 then print(math.abs(nearest.y) .. (nearest.y > 0 and " up" or " down")) end
  if nearest.z ~= 0 then print(math.abs(nearest.z) .. (nearest.z > 0 and " south" or " north")) end
else
  print("There are no ores nearby")
end
```

[Open this program as a file](../examples/nearest_ore.lua)

It prints something like this:

```
Found minecraft:deepslate_diamond_ore
1 east
1 up
2 south
```

More programs with a scanner: [ore finder](../examples/README.md#ore-finder), [ripe crops](../items/manipulator-mark-1.md#example)
and [ore blaster](../items/manipulator-mark-2.md#example).

## Lua methods

The [methods of all modules](../reference/modules.md) are available as well.

### scan

```lua
scan(): ScannedBlock[]
```

Get all blocks nearby. Those in chunks which are not loaded are `minecraft:void_air`.

**Returns** [`ScannedBlock[]`](../reference/metadata-blocks.md#scannedblock)

Returns a list with a table for each block, including air. That is 4913 blocks for a scanner without upgrades.

This is free for a scanner without upgrades. Each level adds a cost of 50 [energy](../guide/energy.md).

```lua
local scanner = peripheral.find("manipulator")
for _, block in ipairs(scanner.scan()) do
  if block.name == "minecraft:diamond_ore" then
    print(block.x, block.y, block.z)
  end
end
```

### getBlockMeta

```lua
getBlockMeta(x: integer, y: integer, z: integer): BlockMeta
```

Get metadata about a single block nearby.

**Parameters**

- `x` (`integer`): How many blocks to the east, or to the west if negative.
- `y` (`integer`): How many blocks up, or down if negative.
- `z` (`integer`): How many blocks to the south, or to the north if negative.

**Returns** [`BlockMeta`](../reference/metadata-blocks.md#blockmeta)

Gives more information than `scan`, such as the text on a sign. See [block metadata](../reference/metadata-blocks.md).

Gives the error "X coordinate out of bounds" (or Y or Z) if it is too far away.

---

[← Using AI and editors](../guide/ai.md) | [Index](../README.md) | [Entity sensor →](sensor.md)
