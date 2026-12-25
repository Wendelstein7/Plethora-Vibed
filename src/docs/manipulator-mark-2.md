> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [Manipulator Mk II](../../docs/items/manipulator-mark-2.md).

The Mk II is a [manipulator](../../docs/items/manipulator-mark-1.md) with five slots. Its modules work together, so one program can
find something with a sensor and shoot it with a laser.

## Features
- **Right-click** one of the five slots with a module to insert it, and with an empty hand to take it out again.
- All modules are part of the same peripheral.
- A second module of the same kind adds nothing. With two scanners, the one with the longest range is used.
- In all other ways it is the same as the [Mk I](../../docs/items/manipulator-mark-1.md#features).

![A manipulator with five modules next to a computer](../../docs/images/pages/manipulator-mark-2.png)

## Crafting

## Where it fits
Place it next to a computer or turtle, or connect it with a wired modem. Computers only see a manipulator which has a
module.

## Example
Finds ores with a [block scanner](../../docs/items/scanner.md), and shoots them with a [laser](../../docs/items/laser.md).

[ore_blaster.lua](../../docs/examples/ore_blaster.lua)

![The manipulator shoots at ores in a wall of stone](../../docs/images/pages/laser.png)

Also have a look at the [laser turret](../../docs/examples/README.md#laser-turret).

## Lua methods
Use these with `peripheral.find("manipulator")`. The [methods of all modules](../../docs/reference/modules.md) are available as
well.

An introspection module has to be [bound to a player](../../docs/items/introspection.md#features) first. `getMetaOwner` is only
available with an introspection module **and** an entity sensor.
