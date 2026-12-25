> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [Daylight sensor](../../docs/items/daylight-detector.md).

A normal daylight sensor tells a computer how light it is, and what the weather is.

## Features
- **Use it as a block as well:** put a daylight sensor next to a computer or on a wired network. It has the same methods, and
  its type is `minecraft:daylight_detector`. It still gives a redstone signal.
- **Together with a [block scanner](../../docs/items/scanner.md)** in the same manipulator or neural interface,
  [`getBlockMeta`](../../docs/items/scanner.md#getblockmeta) also gives the [light](../../docs/reference/metadata-blocks.md#with-a-daylight-sensor)
  of each block.
- **Right-click a manipulator** with a daylight sensor to put it in. Sneak to place it on top as a block instead.

![A monitor with the weather, on top of a computer with a daylight sensor next to it](../../docs/images/pages/daylight-detector.png)

## Crafting
This is Minecraft's own recipe.

## Where it fits

## Example
Shows the weather and how light it is. Press Ctrl+T to stop it.

[weather_station.lua](../../docs/examples/weather_station.lua)

## Lua methods
The [methods of all modules](../../docs/reference/modules.md) are available as well.

## hasSky
This is the case in the Overworld, but not in the Nether.

## getSkyLight
From 0 to 15. It is 15 outside on a clear day and 4 at night, and lower below other blocks. It also gets darker when it
rains.

Gives the error "The world has no sky" if there is none, so check `hasSky` first.

## getBlockLight
From 0 to 15. This is the light of things such as torches, no matter what time it is. Monsters only appear where it is 0.

```lua
local sensor = peripheral.find("minecraft:daylight_detector")
if sensor.getBlockLight() == 0 then
  print("You should place some torches")
end
```

## getWeather
This is the weather of the whole world. You also get `"rain"` in places where it snows, and in deserts,
where no rain falls.
