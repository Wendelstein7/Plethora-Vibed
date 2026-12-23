---
title: Block scanner
description: Find and inspect the blocks around you.
---

<!-- Generated from the code and docs/notes. Run ./gradlew generateDocs after changing either. -->

# Block scanner

The block scanner looks at the blocks around you. See [the guide](../guide/scanner-and-sensor.md) for how positions work.

It reaches 8 blocks in every direction. [Upgrading](../guide/scanner-and-sensor.md#upgrades) it increases this to at most 16.

## scan

```lua
scan(): ScannedBlock[]
```

Get all blocks nearby.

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

## getBlockMeta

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

Errors with "X coordinate out of bounds" (or Y or Z) if it is too far away.
