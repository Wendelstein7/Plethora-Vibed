[Plethora: Vibed docs](../README.md) › [Guides](README.md) › Coming from the original

# Coming from the original

This is an unofficial port of [SquidDev's Plethora](https://github.com/SquidDev-CC/plethora) for Minecraft 1.12, see
[about this fork](../../README.md#about-this-fork). Most programs only need small changes.

## Changed

| Original | Now |
| --- | --- |
| `inventory.getItemMeta(slot)` | `inventory.getItemDetail(slot)` |
| `inventory.getItem(slot).consume()` | `inventory.consume(slot)` |
| `inventory.getItem(slot).drop(limit)` | `inventory.drop(slot, limit)` |
| `heal` of food | `hunger` |
| `minecraft:noteblock` as the name of a module | `minecraft:note_block` |
| `canvas.addItem(position, item, damage, scale)` | `canvas.addItem(position, item, scale)` |
| `"inventory"` and `"ender_chest"` as names in `pushItems` | A [bound introspection module](../items/introspection.md) |

- Launching yourself costs [energy](../guide/energy.md), but you have 250 instead of 100.
- Upgrading a scanner or sensor also needs a netherite ingot.
- `playSound` of a [note block](../items/note-block.md) uses the normal pitch by default, instead of a very low one.
- A keyboard is no longer bound to a computer. Right-click any computer up to 32 blocks away instead.
- The neural interface goes in the face slot of Trinkets Updated, instead of your helmet slot.

## Not available

- Neural interfaces on mobs, and the methods to control them
- The chat recorder
- Computers in minecarts
- Lines on the 3D canvas
- `suck`, and methods to move fluids
- Support for other mods

## New

- The metadata of entities has [`deltaPosX`, `deltaPosY` and `deltaPosZ`](../reference/metadata-entities.md), which also work
  for players who walk.
- `trinkets` in the metadata of players
- `getItemLimit` for inventories
- More information about beehives, and both sides of signs

---

[← Examples](../examples/README.md) | [Index](../README.md) | [Using AI and editors →](ai.md)
