<!-- Generated from the code and src/docs/manipulator-mark-1.md. Run ./gradlew generateDocs after changing either. -->

[Plethora: Vibed docs](../README.md) › [Items and blocks](README.md) › Manipulator Mk I

# Manipulator Mk I

<img src="../images/items/manipulator_mark_1.png" alt="Manipulator Mk I" width="96">

A manipulator is a block which makes modules available to computers. The Mk I holds a single module.

## Features

| Name of the item | Stacks up to |
| --- | --- |
| `plethora:manipulator_mark_1` | 64 |

- **Right-click** the middle with a module to insert it, and with an empty hand to take it out again.
- It can be placed in any direction, on floors as well as walls and ceilings.
- It keeps its module when the chunk unloads, and drops it when you break the block. You need a pickaxe to do so.
- Has its own [energy](../guide/energy.md), which it does not share with players or other manipulators.

![A manipulator with a scanner next to a computer](../images/pages/manipulator-mark-1.png)

## Crafting

![Recipe: Any glass, Gold Ingot, Redstone Dust, Networking Cable, Iron Ingot](../images/recipes/manipulator_mark_1.png)

The rows of the crafting grid, from top to bottom:

1. Any glass, Gold Ingot, Any glass
2. Redstone Dust, Networking Cable, Redstone Dust
3. Iron Ingot, Iron Ingot, Iron Ingot

## Where it fits

Place it next to a computer or turtle, or connect it with a wired modem. Computers only see a manipulator which has a
module.

## Example

Shows how many crops around the manipulator are ripe, using a [block scanner](../items/scanner.md).

```lua
-- Shows how many of the crops around a manipulator are ripe.
-- Needs a manipulator with a block scanner. Also works on a monitor: monitor top crop_watch

-- Crops have an age, which goes up when they grow. These are the ages at which they are ripe.
local RIPE = {
  ["minecraft:wheat"] = 7, ["minecraft:carrots"] = 7, ["minecraft:potatoes"] = 7, ["minecraft:beetroots"] = 3
}

local scanner = peripheral.find("manipulator") or error("No manipulator found", 0)

while true do
  -- Two tables that count crops. The key is the name of the crop, and the value is how many there are.
  local ripe, total = {}, {}

  -- scan() returns a list of all blocks nearby. Each block has a name, a position and a state.
  for _, block in ipairs(scanner.scan()) do
    local age = RIPE[block.name] -- This is nil for all blocks that are not a crop
    if age then
      -- A crop that we did not see before is not in the table yet, so start at 0
      total[block.name] = (total[block.name] or 0) + 1
      if block.state.age == age then ripe[block.name] = (ripe[block.name] or 0) + 1 end
    end
  end

  -- Start again at the top left of an empty screen
  term.clear()
  term.setCursorPos(1, 1)

  if not next(total) then print("There are no crops nearby") end -- next() returns nil for an empty table
  for name, count in pairs(total) do
    -- %s is replaced by a text, and %d by a whole number. gsub removes "minecraft:" from the name.
    print(("%s: %d of %d are ripe"):format(name:gsub("minecraft:", ""), ripe[name] or 0, count))
  end
  sleep(10) -- Crops grow slowly, so there is no need to scan more often
end
```

[Open this program as a file](../examples/crop_watch.lua)

## Lua methods

| Module | What it adds |
| --- | --- |
| [Overlay glasses](../items/glasses.md) | Nothing |
| [Introspection module](../items/introspection.md) | [`getEnder`](../items/introspection.md#getender), [`getEquipment`](../items/introspection.md#getequipment), [`getID`](../items/introspection.md#getid), [`getInventory`](../items/introspection.md#getinventory), [`getName`](../items/introspection.md#getname) |
| [Keyboard](../items/keyboard.md) | Nothing |
| [Kinetic augment](../items/kinetic.md) | Nothing |
| [Frickin' laser beam](../items/laser.md) | [`fire`](../items/laser.md#fire) |
| [Block scanner](../items/scanner.md) | [`getBlockMeta`](../items/scanner.md#getblockmeta), [`scan`](../items/scanner.md#scan) |
| [Entity sensor](../items/sensor.md) | [`getMetaByID`](../items/sensor.md#getmetabyid), [`getMetaByName`](../items/sensor.md#getmetabyname), [`sense`](../items/sensor.md#sense) |
| [Clock](../items/clock.md) | [`getCelestialAngle`](../items/clock.md#getcelestialangle), [`getDay`](../items/clock.md#getday), [`getMoonPhase`](../items/clock.md#getmoonphase), [`getTime`](../items/clock.md#gettime) |
| [Daylight sensor](../items/daylight-detector.md) | [`getBlockLight`](../items/daylight-detector.md#getblocklight), [`getSkyLight`](../items/daylight-detector.md#getskylight), [`getWeather`](../items/daylight-detector.md#getweather), [`hasSky`](../items/daylight-detector.md#hassky) |
| [Note block](../items/note-block.md) | [`playNote`](../items/note-block.md#playnote), [`playSound`](../items/note-block.md#playsound) |

Use these with `peripheral.find("manipulator")`. The [methods of all modules](../reference/modules.md) are available as
well.

An introspection module has to be [bound to a player](../items/introspection.md#features) first.

---

[← Neural connector](neural-connector.md) | [Index](../README.md) | [Manipulator Mk II →](manipulator-mark-2.md)
