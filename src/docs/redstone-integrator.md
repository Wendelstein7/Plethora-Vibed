> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [Redstone integrator](../../docs/items/redstone-integrator.md).

The redstone integrator is a block which reads and gives redstone signals on all six of its sides.

## Features
- It is a normal peripheral with the type `redstone_integrator`, so one computer can use many of them.
- It uses the directions of the world (`north`, `south`, `east`, `west`, `up` and `down`), and not the sides of the
  computer. `top` and `bottom` can be used instead of `up` and `down`.
- Signals can be on or off, have a strength from 0 to 15, or be bundled with 16 colours.
- It also powers the blocks next to it, just like a repeater does.
- Do not put a lever or button on the integrator itself, because it then powers everything around the integrator. Put it
  on a block next to the integrator.
- You need a pickaxe to break it.

![A redstone integrator with three lamps, one of which is on](../../docs/images/pages/redstone-integrator.png)

## Crafting

## Where it fits
Place it next to a computer, or connect it with a wired modem to use it from far away.

## Example
A traffic light, which you can turn on and off with a lever.

[traffic_light.lua](../../docs/examples/traffic_light.lua)

Also have a look at [a door for certain players](../../docs/examples/README.md#door-for-certain-players).

## Lua methods
All methods which have `Analog` in their name are also available with `Analogue`.

## Events
Your program gets a `redstone` event when an input changes. This event contains the name of the integrator. The computer's
own `redstone` event has no name:

```lua
local integrator = peripheral.find("redstone_integrator")
while true do
  local _, name = os.pullEvent("redstone")
  if name then print("Changed: " .. name, integrator.getInput("north")) end
end
```

## getSides
Returns the names in capital letters, such as `"NORTH"`. Other methods ignore the difference.

## setOutput
- `on`: Whether to give a signal.

## getOutput

## getInput

## setAnalogOutput
- `strength`: The strength of the signal, from 0 to 15.

Gives the error "Power out of range" for any other number.

## getAnalogOutput

## getAnalogInput
Returns the strength of the signal, from 0 to 15.

## setBundledOutput
- `colours`: The colours which are on, as used by [`colours`](https://tweaked.cc/module/colors.html).

Bundled signals work between redstone integrators and computers, and with mods which add bundled cables.

```lua
local integrator = peripheral.find("redstone_integrator")
integrator.setBundledOutput("up", colours.combine(colours.red, colours.blue))
```

## getBundledOutput

## getBundledInput

## testBundledInput
- `colours`: The colours to check. All of them have to be on.
