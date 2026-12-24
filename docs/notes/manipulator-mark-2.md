The Mk II is a [manipulator](../items/manipulator-mark-1.md) with five slots. Its modules work together, so one program can
find something with a sensor and shoot it with a laser.

## Features
- **Right-click** one of the five slots with a module to insert it, and with an empty hand to take it out again.
- All modules are part of the same peripheral.
- Several modules of the same kind have no use. With two scanners, the last one decides the range.
- In all other ways it is the same as the [Mk I](../items/manipulator-mark-1.md#features).

![A manipulator with five modules next to a computer](../public/images/pages/manipulator-mark-2.png)

## Crafting

## Where it fits
Place it next to a computer or turtle, or connect it with a wired modem. Computers only see a manipulator which has a
module.

## Example
Finds ores with a [block scanner](../items/scanner.md), and shoots them with a [laser](../items/laser.md).

<<< @/examples/ore_blaster.lua

![The manipulator shoots at ores in a wall of stone](../public/images/pages/laser.png)

Also have a look at the [laser turret](../guide/examples.md#laser-turret).

## Lua methods
Use these with `peripheral.find("manipulator")`. The [methods of all modules](../reference/modules.md) are available as
well.

An introspection module has to be [bound to a player](../items/introspection.md#features) first. `getMetaOwner` is only
available with an introspection module **and** an entity sensor.
