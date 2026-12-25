<!-- Generated from the code and src/docs/manipulator-mark-2.md. Run ./gradlew generateDocs after changing either. -->

[Plethora: Vibed docs](../README.md) › [Items and blocks](README.md) › Manipulator Mk II

# Manipulator Mk II

<img src="../images/items/manipulator_mark_2.png" alt="Manipulator Mk II" width="96">

The Mk II is a [manipulator](../items/manipulator-mark-1.md) with five slots. Its modules work together, so one program can
find something with a sensor and shoot it with a laser.

## Features

| Name of the item | Stacks up to |
| --- | --- |
| `plethora:manipulator_mark_2` | 64 |

- **Right-click** one of the five slots with a module to insert it, and with an empty hand to take it out again.
- All modules are part of the same peripheral.
- A second module of the same kind adds nothing. With two scanners, the one with the longest range is used.
- In all other ways it is the same as the [Mk I](../items/manipulator-mark-1.md#features).

![A manipulator with five modules next to a computer](../images/pages/manipulator-mark-2.png)

## Crafting

![Recipe: Gold Ingot, Redstone Dust, Manipulator Mk I, Iron Ingot](../images/recipes/manipulator_mark_2.png)

The rows of the crafting grid, from top to bottom:

1. Gold Ingot, Gold Ingot, Gold Ingot
2. Redstone Dust, Manipulator Mk I, Redstone Dust
3. Iron Ingot, Iron Ingot, Iron Ingot

## Where it fits

Place it next to a computer or turtle, or connect it with a wired modem. Computers only see a manipulator which has a
module.

## Example

Finds ores with a [block scanner](../items/scanner.md), and shoots them with a [laser](../items/laser.md).

```lua
-- Shoots all ores around it with a laser, so you only have to pick up what drops.
-- Needs a manipulator with a block scanner and a frickin' laser beam. It breaks everything that is in the way!

-- A manipulator has the methods of all its modules: scan is from the scanner, and fire is from the laser
local manipulator = peripheral.find("manipulator") or error("No manipulator found", 0)

-- Checks whether an ore is still there, by looking at that one block again.
-- Input: ore, a block from scan(). Output: true if it is still there, and false if it is gone.
local function isThere(ore)
  return manipulator.getBlockMeta(ore.x, ore.y, ore.z).name == ore.name
end

for _, ore in ipairs(manipulator.scan()) do
  if ore.name:find("_ore$") then -- The $ means: the end of the name
    -- The laser needs a direction, but we have a position. Turn that into two angles, in degrees.
    -- Yaw is the direction around the manipulator: 0 is south, and 90 is west.
    local yaw = math.deg(math.atan2(-ore.x, ore.z))
    -- Pitch is how far up or down: -90 is up, and 90 is down. math.sqrt gives the distance over the ground.
    local pitch = math.deg(-math.atan2(ore.y, math.sqrt(ore.x ^ 2 + ore.z ^ 2)))

    -- One shot may not be enough if there are other blocks in the way. Give up after 10 shots.
    local shots = 0
    while isThere(ore) and shots < 10 do
      manipulator.fire(yaw, pitch, 5) -- 5 is the highest potency
      shots = shots + 1
      sleep(0.5) -- Give the laser some time to get there
    end
    print(isThere(ore) and "Could not reach " .. ore.name or "Got " .. ore.name)
  end
end
```

[Open this program as a file](../examples/ore_blaster.lua)

![The manipulator shoots at ores in a wall of stone](../images/pages/laser.png)

Also have a look at the [laser turret](../examples/README.md#laser-turret).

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

An introspection module has to be [bound to a player](../items/introspection.md#features) first. `getMetaOwner` is only
available with an introspection module **and** an entity sensor.

---

[← Manipulator Mk I](manipulator-mark-1.md) | [Index](../README.md) | [Redstone integrator →](redstone-integrator.md)
