<!-- Generated from the code and src/docs/daylight-detector.md. Run ./gradlew generateDocs after changing either. -->

[Plethora: Vibed docs](../README.md) › [Items and blocks](README.md) › Daylight sensor

# Daylight sensor

<img src="../images/items/daylight_detector.png" alt="Daylight sensor" width="96">

A normal daylight sensor tells a computer how light it is, and what the weather is.

## Features

| Name of the item | Name of the module | Stacks up to |
| --- | --- | --- |
| `minecraft:daylight_detector` | `minecraft:daylight_detector` | 64 |

- **Use it as a block as well:** put a daylight sensor next to a computer or on a wired network. It has the same methods, and
  its type is `minecraft:daylight_detector`. It still gives a redstone signal.
- **Together with a [block scanner](../items/scanner.md)** in the same manipulator or neural interface,
  [`getBlockMeta`](../items/scanner.md#getblockmeta) also gives the [light](../reference/metadata-blocks.md#with-a-daylight-sensor)
  of each block.
- **Right-click a manipulator** with a daylight sensor to put it in. Sneak to place it on top as a block instead.

![A monitor with the weather, on top of a computer with a daylight sensor next to it](../images/pages/daylight-detector.png)

## Crafting

![Recipe: Glass, Nether Quartz, Any wooden slab](../images/recipes/daylight_detector.png)

The rows of the crafting grid, from top to bottom:

1. Glass, Glass, Glass
2. Nether Quartz, Nether Quartz, Nether Quartz
3. Any wooden slab, Any wooden slab, Any wooden slab

This is Minecraft's own recipe.

## Where it fits

| Place | Slot | What it adds |
| --- | --- | --- |
| [Manipulator](../items/manipulator-mark-1.md) | Any slot | [`getBlockLight`](#getblocklight), [`getSkyLight`](#getskylight), [`getWeather`](#getweather), [`hasSky`](#hassky) |
| [Neural interface](../items/neural-interface.md) | Any of the five module slots | [`getBlockLight`](#getblocklight), [`getSkyLight`](#getskylight), [`getWeather`](#getweather), [`hasSky`](#hassky) |
| Turtle | Left or right upgrade | [`getBlockLight`](#getblocklight), [`getSkyLight`](#getskylight), [`getWeather`](#getweather), [`hasSky`](#hassky) |
| Pocket computer | Back or top upgrade | [`getBlockLight`](#getblocklight), [`getSkyLight`](#getskylight), [`getWeather`](#getweather), [`hasSky`](#hassky) |

## Example

Shows the weather and how light it is. Press Ctrl+T to stop it.

```lua
-- Shows the weather, and how light it is.
-- Needs a daylight sensor: as a module in anything it fits in, or as a block next to the computer.

-- Look for a manipulator, then for a daylight sensor (also in a turtle or pocket computer), and then in a neural
-- interface
local sensor = peripheral.find("manipulator") or peripheral.find("minecraft:daylight_detector") or peripheral.wrap("back")
if not sensor or not sensor.getWeather then error("This program needs a daylight sensor", 0) end

while true do
  -- Light levels go from 0 (dark) to 15 (bright).
  -- getSkyLight gives an error in worlds without a sky, such as the Nether. So check that first, and use 0 there.
  local sky = sensor.hasSky() and sensor.getSkyLight() or 0
  local block = sensor.getBlockLight() -- The light of torches, lava and other blocks

  -- Start again at the top left of an empty screen
  term.clear()
  term.setCursorPos(1, 1)
  print("Weather: " .. sensor.getWeather()) -- "clear", "rain" or "thunder"
  print("Light from the sky: " .. sky)
  print("Light from blocks: " .. block)
  -- Monsters only appear in places without light from blocks, and with little light from the sky
  if sky <= 7 and block == 0 then print("Watch out for monsters!") end
  sleep(1)
end
```

[Open this program as a file](../examples/weather_station.lua)

## Lua methods

The [methods of all modules](../reference/modules.md) are available as well.

### hasSky

```lua
hasSky(): boolean
```

Check whether this world has a sky.

**Returns** `boolean`

This is the case in the Overworld, but not in the Nether.

### getSkyLight

```lua
getSkyLight(): integer
```

Get the light level from the sky.

**Returns** `integer`

From 0 to 15. It is 15 outside on a clear day and 4 at night, and lower below other blocks. It also gets darker when it
rains.

Gives the error "The world has no sky" if there is none, so check `hasSky` first.

### getBlockLight

```lua
getBlockLight(): integer
```

Get the light level from blocks nearby.

**Returns** `integer`

From 0 to 15. This is the light of things such as torches, no matter what time it is. Monsters only appear where it is 0.

```lua
local sensor = peripheral.find("minecraft:daylight_detector")
if sensor.getBlockLight() == 0 then
  print("You should place some torches")
end
```

### getWeather

```lua
getWeather(): string
```

Get the weather: "clear", "rain" or "thunder".

**Returns** `string`

This is the weather of the whole world. You also get `"rain"` in places where it snows, and in deserts,
where no rain falls.

---

[← Clock](clock.md) | [Index](../README.md) | [Note block →](note-block.md)
