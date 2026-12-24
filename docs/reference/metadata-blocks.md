<!-- Generated from the code and src/docs/metadata-blocks.md. Run ./gradlew generateDocs after changing either. -->

[Plethora: Vibed docs](../README.md) › [Reference](README.md) › Block metadata

# Block metadata

This is what [`scan`](../items/scanner.md#scan) and [`getBlockMeta`](../items/scanner.md#getblockmeta) return.

## ScannedBlock

What `scan` returns for each block.

| Field | Type | Description |
| --- | --- | --- |
| `x` | `integer` | How many blocks to the east, seen from the scanner. |
| `y` | `integer` | How many blocks up, seen from the scanner. |
| `z` | `integer` | How many blocks to the south, seen from the scanner. |
| `name` | `string` | Its ID, such as `"minecraft:furnace"`. |
| `state` | `table` | Its properties, such as `{ facing = "north", lit = false }`. These are the same as in the F3 screen. |

## BlockMeta

What `getBlockMeta` returns.

| Field | Type | Description |
| --- | --- | --- |
| `name` | `string` | Its ID, such as `"minecraft:furnace"`. |
| `displayName` | `string` | Its name, such as `"Furnace"`. |
| `translationKey` | `string` | The key of its name, such as `"block.minecraft.furnace"`. |
| `state` | `table` | Its properties, such as `{ facing = "north", lit = false }`. These are the same as in the F3 screen. |
| `hardness` | `number` | How hard it is to break. -1 for blocks which can not be broken, such as bedrock. |
| `colour` | `integer` | Its colour on a map, as `0xRRGGBB`. Also available as `color`. |
| `color` | `integer` | See `colour`. |

### Signs
| Field | Type | Description |
| --- | --- | --- |
| `lines` | `string[]` | All lines of text: four on the front, and then four on the back. |

### Beehives and bee nests
| Field | Type | Description |
| --- | --- | --- |
| `beeCount` | `integer` | How many bees are inside. |
| `honeyLevel` | `integer` | How much honey there is, from 0 to 5. |

### With a daylight sensor
Only if there is a [daylight sensor](../items/daylight-detector.md) in the same manipulator or neural interface.

| Field | Type | Description |
| --- | --- | --- |
| `light.block` | `integer` | The light level from blocks nearby, from 0 to 15. |
| `light.sky` | `integer` | The light level from the sky, from 0 to 15. Missing in worlds without a sky. |

## Examples

A furnace, from `getBlockMeta`:

```lua
{
  color = 7368816,
  colour = 7368816,
  displayName = "Furnace",
  hardness = 3.5,
  name = "minecraft:furnace",
  state = { facing = "north", lit = false },
  translationKey = "block.minecraft.furnace",
}
```

A sign, from `getBlockMeta`:

```lua
{
  color = 9402184,
  colour = 9402184,
  displayName = "Oak Sign",
  hardness = 1,
  lines = { "Shop", "", "Open from", "8 to 20", "", "", "", "" },
  name = "minecraft:oak_sign",
  state = { rotation = 8, waterlogged = false },
  translationKey = "block.minecraft.oak_sign",
}
```

The same furnace, from `scan`:

```lua
{
  name = "minecraft:furnace",
  state = { facing = "north", lit = false },
  x = 1,
  y = -1,
  z = 3,
}
```

---

[← Entity metadata](metadata-entities.md) | [Index](../README.md) | [Item details →](metadata-items.md)
