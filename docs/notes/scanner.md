The block scanner looks at the blocks around you. See [the guide](../guide/scanner-and-sensor.md) for how positions work.

## Features
- It reaches 8 blocks in every direction. [Upgrading](../guide/scanner-and-sensor.md#upgrades) it increases this to at most 16.
- **Hold it in either hand** to see nearby ores through walls, without any computer. Each ore has its own colour, which
  you can change in the settings of Plethora with Mod Menu.

![Coloured lights show ores through the ground, while holding a scanner](../public/images/pages/scanner.png)

## Crafting
The second recipe increases the level of the scanner by one, until it reaches 16 blocks.

## Where it fits
Turtles and pocket computers can not hold a scanner with a higher level.

## Example
Tells you how to get to the nearest ore. This works wherever the scanner is.

<<< @/examples/nearest_ore.lua

It prints something like this:

```
Found minecraft:deepslate_diamond_ore
1 east
1 up
2 south
```

More programs with a scanner: [ore finder](../guide/examples.md#ore-finder), [ripe crops](../items/manipulator-mark-1.md#example)
and [ore blaster](../items/manipulator-mark-2.md#example).

## Lua methods
The [methods of all modules](../reference/modules.md) are available as well.

## scan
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

## getBlockMeta
- `x`: How many blocks to the east, or to the west if negative.
- `y`: How many blocks up, or down if negative.
- `z`: How many blocks to the south, or to the north if negative.

Gives more information than `scan`, such as the text on a sign. See [block metadata](../reference/metadata-blocks.md).

Errors with "X coordinate out of bounds" (or Y or Z) if it is too far away.
