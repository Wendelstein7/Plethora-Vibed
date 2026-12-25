> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [Block scanner](../../docs/items/scanner.md).

The block scanner looks at the blocks around you. See [the guide](../../docs/guide/scanner-and-sensor.md) for how positions work.

## Features
- It reaches 8 blocks in every direction. [Upgrading](../../docs/guide/scanner-and-sensor.md#upgrades) it increases this to at most 16.
- **Hold it in either hand** to see nearby ores through walls, without any computer. Each ore has its own colour, which
  you can change with Mod Menu, or in `config/plethora.hocon`.

![Coloured lights show ores through the ground, while holding a scanner](../../docs/images/pages/scanner.png)

## Crafting
The second recipe increases the level of the scanner by one, until it reaches 16 blocks.

## Where it fits
Turtles and pocket computers cannot hold a scanner with a higher level.

## Example
Tells you how to get to the nearest ore. This works wherever the scanner is.

[nearest_ore.lua](../../docs/examples/nearest_ore.lua)

It prints something like this:

```
Found minecraft:deepslate_diamond_ore
1 east
1 up
2 south
```

More programs with a scanner: [ore finder](../../docs/examples/README.md#ore-finder), [ripe crops](../../docs/items/manipulator-mark-1.md#example)
and [ore blaster](../../docs/items/manipulator-mark-2.md#example).

## Lua methods
The [methods of all modules](../../docs/reference/modules.md) are available as well.

## scan
Returns a list with a table for each block, including air. That is 4913 blocks for a scanner without upgrades.

This is free for a scanner without upgrades. Each level adds a cost of 50 [energy](../../docs/guide/energy.md).

```lua
local scanner = peripheral.find("manipulator")
for _, block in ipairs(scanner.scan()) do
  if block.name == "minecraft:diamond_ore" then
    print(block.x, block.y, block.z)
  end
end
```

## getBlockMeta
- `x`: How many blocks to the east, or to the west if negative.
- `y`: How many blocks up, or down if negative.
- `z`: How many blocks to the south, or to the north if negative.

Gives more information than `scan`, such as the text on a sign. See [block metadata](../../docs/reference/metadata-blocks.md).

Gives the error "X coordinate out of bounds" (or Y or Z) if it is too far away.
