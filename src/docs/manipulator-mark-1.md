> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [Manipulator Mk I](../../docs/items/manipulator-mark-1.md).

A manipulator is a block which makes modules available to computers. The Mk I holds a single module.

## Features
- **Right-click** the middle with a module to insert it, and with an empty hand to take it out again.
- It can be placed in any direction, on floors as well as walls and ceilings.
- It keeps its module when the chunk unloads, and drops it when you break the block. You need a pickaxe to do so.
- Has its own [energy](../../docs/guide/energy.md), which it does not share with players or other manipulators.

![A manipulator with a scanner next to a computer](../../docs/images/pages/manipulator-mark-1.png)

## Crafting

## Where it fits
Place it next to a computer or turtle, or connect it with a wired modem. Computers only see a manipulator which has a
module.

## Example
Shows how many crops around the manipulator are ripe, using a [block scanner](../../docs/items/scanner.md).

[crop_watch.lua](../../docs/examples/crop_watch.lua)

## Lua methods
Use these with `peripheral.find("manipulator")`. The [methods of all modules](../../docs/reference/modules.md) are available as
well.

An introspection module has to be [bound to a player](../../docs/items/introspection.md#features) first.
