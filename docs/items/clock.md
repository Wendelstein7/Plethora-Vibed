<!-- Generated from the code and src/docs/clock.md. Run ./gradlew generateDocs after changing either. -->

[Plethora: Vibed docs](../README.md) › [Items and blocks](README.md) › Clock

# Clock

<img src="../images/items/clock.png" alt="Clock" width="96">

A normal clock tells a computer the time, the day and the phase of the moon.

## Features

| Name of the item | Name of the module | Stacks up to |
| --- | --- | --- |
| `minecraft:clock` | `minecraft:clock` | 64 |

- It works everywhere, also inside or underground.
- In the Nether, which has no time of its own, it gives the time of the Overworld.
- **Right-click a manipulator** with a clock to put it in.

![A monitor which tells you to go to bed, on top of a computer with a clock in a manipulator](../images/pages/clock.png)

## Crafting

![Recipe: Gold Ingot, Redstone Dust](../images/recipes/clock.png)

The rows of the crafting grid, from top to bottom:

1. *empty*, Gold Ingot, *empty*
2. Gold Ingot, Redstone Dust, Gold Ingot
3. *empty*, Gold Ingot, *empty*

This is Minecraft's own recipe.

## Where it fits

| Place | Slot | What it adds |
| --- | --- | --- |
| [Manipulator](../items/manipulator-mark-1.md) | Any slot | [`getCelestialAngle`](#getcelestialangle), [`getDay`](#getday), [`getMoonPhase`](#getmoonphase), [`getTime`](#gettime) |
| [Neural interface](../items/neural-interface.md) | Any of the five module slots | [`getCelestialAngle`](#getcelestialangle), [`getDay`](#getday), [`getMoonPhase`](#getmoonphase), [`getTime`](#gettime) |
| Turtle | Left or right upgrade | [`getCelestialAngle`](#getcelestialangle), [`getDay`](#getday), [`getMoonPhase`](#getmoonphase), [`getTime`](#gettime) |
| Pocket computer | Back or top upgrade | [`getCelestialAngle`](#getcelestialangle), [`getDay`](#getday), [`getMoonPhase`](#getmoonphase), [`getTime`](#gettime) |

## Example

Tells you when you can go to bed. Press Ctrl+T to stop it.

```lua
-- Tells you when it is time to go to bed.
-- Needs a clock, in anything it fits in.

-- Look for the clock in a manipulator, then in a turtle or pocket computer, and then in a neural interface
local clock = peripheral.find("manipulator") or peripheral.find("minecraft:clock") or peripheral.wrap("back")
-- A manipulator without a clock has no method getTime. The 0 hides the line number in the error message.
if not clock or not clock.getTime then error("This program needs a clock", 0) end

-- Whether it was night the last time we looked. It is nil at first, so the program always starts with a message.
local night
while true do
  -- The time is in ticks: a day has 24000 of them, and starts at 0 in the morning.
  -- You can sleep between these times, or whenever there is a thunderstorm.
  local time = clock.getTime()
  local isNight = time >= 12542 and time <= 23459

  -- Only print something when night changes to day, or day to night
  if isNight ~= night then
    night = isNight
    if night then
      print("Time for bed!")
    else
      print("Good morning, it is day " .. clock.getDay())
    end
  end
  sleep(1)
end
```

[Open this program as a file](../examples/bedtime.lua)

## Lua methods

The [methods of all modules](../reference/modules.md) are available as well.

ComputerCraft can tell the time by itself as well: `os.time()` gives it in hours, and `os.day()` gives the day.

### getTime

```lua
getTime(): integer
```

Get the time of the day, in ticks.

**Returns** `integer`

A day has 24000 ticks. It starts at 0, a bit after sunrise. Noon is at 6000, sunset is around 12000 and midnight is at 18000.

```lua
local clock = peripheral.find("manipulator")
if clock.getTime() < 12000 then
  print("It is day")
else
  print("It is night")
end
```

### getDay

```lua
getDay(): integer
```

Get the number of days that have passed in this world.

**Returns** `integer`

Starts at 0. Sleeping goes to the next day.

### getCelestialAngle

```lua
getCelestialAngle(): number
```

Get the angle of the sun in degrees. It is 0 when right above you.

**Returns** `number`

It is 0 at noon and 180 at midnight. In between it is around 80 at sunset and 280 at sunrise.

### getMoonPhase

```lua
getMoonPhase(): integer
```

Get the phase of the moon, from 0 to 7.

**Returns** `integer`

0 is a full moon and 4 is a new moon. The phases before 4 get smaller, and those after it get larger again. More slimes
appear in swamps when the moon is fuller.

```lua
if peripheral.find("manipulator").getMoonPhase() == 0 then
  print("There is a full moon tonight")
end
```

---

[← Keyboard](keyboard.md) | [Index](../README.md) | [Daylight sensor →](daylight-detector.md)
