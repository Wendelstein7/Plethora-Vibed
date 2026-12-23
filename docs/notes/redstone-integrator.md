The redstone integrator is a block which reads and gives redstone signals on all six of its sides. It is a normal
peripheral, so it can be next to a computer or on a wired network. Its type is `redstone_integrator`.

It uses the directions of the world (`north`, `south`, `east`, `west`, `up` and `down`), and not the sides of the computer.
`top` and `bottom` can be used instead of `up` and `down`.

All methods which have `Analog` in their name are also available with `Analogue`.

## Events
A `redstone` event is queued when an input changes. Unlike that of a computer, it contains the name of the integrator:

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

Errors with "Power out of range" for any other number.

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
