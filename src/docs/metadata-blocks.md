> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [Block metadata](../../docs/reference/metadata-blocks.md).

This is what [`scan`](../../docs/items/scanner.md#scan) and [`getBlockMeta`](../../docs/items/scanner.md#getblockmeta) return.

## ScannedBlock
What `scan` returns for each block.

- `x` (integer): How many blocks to the east, seen from the scanner.
- `y` (integer): How many blocks up, seen from the scanner.
- `z` (integer): How many blocks to the south, seen from the scanner.
- `name` (string): Its ID, such as `"minecraft:furnace"`.
- `state` (table): Its properties, such as `{ facing = "north", lit = false }`. These are the same as in the F3 screen.

## BlockMeta
What `getBlockMeta` returns.

- `name` (string): Its ID, such as `"minecraft:furnace"`.
- `displayName` (string): Its name, such as `"Furnace"`.
- `translationKey` (string): The key of its name, such as `"block.minecraft.furnace"`.
- `state` (table): Its properties, such as `{ facing = "north", lit = false }`. These are the same as in the F3 screen.
- `hardness` (number): How hard it is to break. -1 for blocks which can not be broken, such as bedrock.
- `colour` (integer): Its colour on a map, as `0xRRGGBB`. Also available as `color`.
- `color` (integer): See `colour`.

### Signs
- `lines` (string[]): All lines of text: four on the front, and then four on the back.

### Beehives and bee nests
- `beeCount` (integer): How many bees are inside.
- `honeyLevel` (integer): How much honey there is, from 0 to 5.

### With a daylight sensor
Only if there is a [daylight sensor](../../docs/items/daylight-detector.md) in the same manipulator or neural interface.

- `light.block` (integer): The light level from blocks nearby, from 0 to 15.
- `light.sky` (integer): The light level from the sky, from 0 to 15. Missing in worlds without a sky.
