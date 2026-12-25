> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [llms.txt](../../docs/llms.txt).

# Plethora: Vibed

> Plethora is an addon for CC: Tweaked (ComputerCraft), for Minecraft 26.4.1 with Fabric. It gives Lua programs access to
> the world and the player: scanning blocks, sensing entities, reading inventories, firing lasers, moving, and drawing on
> the screen and in the world.

This is the documentation of Plethora: Vibed 2.x, an unofficial fork for recent versions of Minecraft, which SquidDev (the
author of the original Plethora) does not endorse or support. The original for Minecraft 1.12 has different methods, so do
not rely on knowledge or examples of that version.

Keep these facts in mind when writing programs:

- Programs run on CC: Tweaked, which uses Lua 5.2 with parts of 5.3. Its own documentation is at https://tweaked.cc.
- Get the methods of modules with `peripheral.wrap("back")` in a neural interface, `peripheral.find("manipulator")` for a
  manipulator, and for example `peripheral.find("plethora:scanner")` in a turtle or pocket computer.
- Call methods with a dot, not a colon: `scanner.scan()`.
- Only the methods of modules which are present exist. `getMetaOwner` needs both an introspection module and an entity
  sensor.
- Positions are relative to the module: `x` is east, `y` is up and `z` is south. In a neural interface they are relative
  to the player's eyes, but in a pocket computer to their feet.
- A player wears a neural interface in the helmet slot: `armor.helmet` in the metadata. If the server has the mod Trinkets
  Updated, it is in `trinkets.head.face[1]`. Without that mod, `trinkets` is an empty table.
- Yaw 0 is south, 90 is west, 180 is north and -90 is east. Pitch -90 is up and 90 is down.
- Colours are `0xRRGGBBAA`. Always include the alpha: `0xFF0000FF` is red, but `0xFF0000` is not.
- The 2D canvas is always 512 by 288. Create objects once and change them with their methods, instead of clearing and
  redrawing the canvas.
- A canvas keeps its contents after a program ends or the computer restarts, so start with `clear()`.
- Use `getItemDetail(slot)`, and not `getItemMeta` or `getItem`, which only the original had.
- Loops have to yield: use `sleep` or wait for an event.
