[Plethora: Vibed docs](../README.md) › [Guides](README.md) › Coming from the original

# Coming from the original

This is an unofficial port of [SquidDev's Plethora](https://github.com/SquidDev-CC/plethora) for Minecraft 1.12, see
[about this fork](../../README.md#about-this-fork). Most programs only need small changes.
There are also other versions, see [all versions compared](#all-versions-compared).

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

## All versions compared

> [!NOTE]
> This was checked on 25 December 2026, using the source code of each version. The others may have changed since then, so
> have a look at their own pages for the latest information.

| | Plethora: Vibed | [Plethora](https://github.com/SquidDev-CC/plethora) | [Plethora-Fabric](https://github.com/SwitchCraftCC/Plethora-Fabric) | [Re-Plethora](https://github.com/ReconnectedCC/Re-Plethora) |
| --- | --- | --- | --- | --- |
| Made by | Wendelstein7, with an LLM | SquidDev | SwitchCraft | ReconnectedCC |
| Based on | Plethora-Fabric | The original | Plethora | Plethora-Fabric |
| Version compared | 2.1.0 | 1.2.3 | 1.13.0 | 1.19.6 |
| Last change | December 2026 | August 2021, archived | March 2026 | November 2026 |
| Minecraft | 26.3 | 1.12.2 | 1.20.1 | 1.21.1 |
| Mod loader | Fabric | Forge | Fabric | Fabric |
| **Items and blocks** | | | | |
| Scanner, sensor, introspection, kinetic, laser, glasses and keyboard | Yes | Yes | Yes | Yes |
| Manipulators and neural interface | Yes | Yes | Yes | Yes |
| Neural interface is worn | In the face slot of Trinkets Updated | As a helmet | In the face slot of Trinkets | In the face slot of Trinkets |
| [Redstone integrator](../items/redstone-integrator.md) | Yes | Yes | Yes | No |
| [Clock](../items/clock.md), [daylight sensor](../items/daylight-detector.md) and [note block](../items/note-block.md) as modules | Yes | Yes | No | No |
| Chat recorder | No | Yes | No | No |
| Neural interfaces on mobs | No | Yes | No | No |
| Computers in minecarts | No | Yes | No | No |
| **Lua methods** | | | | |
| 2D canvas, and boxes, items and frames in the world | Yes | Yes | Yes | Yes |
| Lines on the 3D canvas | No | Yes | No | No |
| `suck`, and methods to move fluids | No | Yes | No | No |
| `getItemLimit` for inventories | Yes | No | Yes | Yes |
| `raycast` for scanners | No | No | No | Yes |
| `isSwinging` and `stopSwinging` for the kinetic augment | No | No | No | Yes |
| `deltaPosX`, `deltaPosY` and `deltaPosZ` of entities | Yes | No | Yes | Yes |
| `boundingBox` of entities | No | No | No | Yes |
| Items inside of a shulker box item | No | No | No | Yes |
| **Other** | | | | |
| Support for other mods | No | Many, such as Applied Energistics 2 | SwitchCraft's own mods | SwitchCraft's own mods, EMI, Figura and Ledger |
| `/plethora` command | No | Yes | No | No |

This only lists what programs and players notice the most. Each version also has its own fixes.

---

[← Examples](../examples/README.md) | [Index](../README.md) | [Using AI and editors →](ai.md)
