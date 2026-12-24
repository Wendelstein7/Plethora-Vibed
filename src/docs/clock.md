> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [Clock](../../docs/items/clock.md).

A normal clock tells a computer the time, the day and the phase of the moon.

## Features
- It works everywhere, also inside or underground.
- In the Nether, which has no time of its own, it gives the time of the Overworld.
- **Right-click a manipulator** with a clock to put it in.

![A monitor which tells you to go to bed, on top of a computer with a clock in a manipulator](../../docs/images/pages/clock.png)

## Crafting
This is Minecraft's own recipe.

## Where it fits

## Example
Tells you when you can go to bed. Press Ctrl+T to stop it.

[bedtime.lua](../../docs/examples/bedtime.lua)

## Lua methods
The [methods of all modules](../../docs/reference/modules.md) are available as well.

ComputerCraft can tell the time by itself as well: `os.time()` gives it in hours, and `os.day()` gives the day.

## getTime
A day has 24000 ticks. It starts at 0, a bit after sunrise. Noon is at 6000, sunset is around 12000 and midnight is at 18000.

```lua
local clock = peripheral.find("manipulator")
if clock.getTime() < 12000 then
  print("It is day")
else
  print("It is night")
end
```

## getDay
Starts at 0. Sleeping goes to the next day.

## getCelestialAngle
It is 0 at noon and 180 at midnight. In between it is around 80 at sunset and 280 at sunrise.

## getMoonPhase
0 is a full moon and 4 is a new moon. The phases before 4 get smaller, and those after it get larger again. More slimes
appear in swamps when the moon is fuller.

```lua
if peripheral.find("manipulator").getMoonPhase() == 0 then
  print("There is a full moon tonight")
end
```
