<!-- Generated from the code and src/docs/redstone-integrator.md. Run ./gradlew generateDocs after changing either. -->

[Plethora: Vibed docs](../README.md) › [Items and blocks](README.md) › Redstone integrator

# Redstone integrator

<img src="../images/items/redstone_integrator.png" alt="Redstone integrator" width="96">

The redstone integrator is a block which reads and gives redstone signals on all six of its sides.

## Features

| Name of the item | Stacks up to |
| --- | --- |
| `plethora:redstone_integrator` | 64 |

- It is a normal peripheral with the type `redstone_integrator`, so one computer can use many of them.
- It uses the directions of the world (`north`, `south`, `east`, `west`, `up` and `down`), and not the sides of the
  computer. `top` and `bottom` can be used instead of `up` and `down`.
- Signals can be on or off, have a strength from 0 to 15, or be bundled with 16 colours.
- It also powers the blocks next to it, just like a repeater does.
- Do not put a lever or button on the integrator itself, because it then powers everything around the integrator. Put it
  on a block next to the integrator.
- You need a pickaxe to break it.

![A redstone integrator with three lamps, one of which is on](../images/pages/redstone-integrator.png)

## Crafting

![Recipe: Stone, Redstone Dust, Networking Cable](../images/recipes/redstone_integrator.png)

The rows of the crafting grid, from top to bottom:

1. Stone, Redstone Dust, Stone
2. Redstone Dust, Networking Cable, Redstone Dust
3. Stone, Redstone Dust, Stone

## Where it fits

Place it next to a computer, or connect it with a wired modem to use it from far away.

## Example

A traffic light, which you can turn on and off with a lever.

```lua
-- A traffic light with three lamps, which only works while a lever is on.
-- Needs a redstone integrator with lamps on three sides, and a block with a lever on top of it.
-- Do not put the lever on the integrator itself, as that turns on all lamps at once.
local integrator = peripheral.find("redstone_integrator") or error("No redstone integrator found", 0)

-- The side of the integrator that each lamp is on. An integrator uses directions, and not "left" or "right".
local RED, YELLOW, GREEN = "north", "east", "south"

-- Turns one lamp on, and the other lamps off.
-- Input: lamp, the side of the lamp to turn on. With nil, all lamps go off.
local function show(lamp)
  for _, side in ipairs { RED, YELLOW, GREEN } do
    -- "side == lamp" is true for one of the three sides only
    integrator.setOutput(side, side == lamp)
  end
end

while true do
  if integrator.getInput("up") then -- The lever is on
    -- Each lamp stays on for some seconds
    show(RED) sleep(3)
    show(GREEN) sleep(3)
    show(YELLOW) sleep(1)
  else
    show(nil)
    os.pullEvent("redstone") -- Wait until the lever changes
  end
end
```

[Open this program as a file](../examples/traffic_light.lua)

Also have a look at [a door for certain players](../examples/README.md#door-for-certain-players).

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

### getSides

```lua
getSides(): string[]
```

Get the names of all sides.

**Returns** `string[]`

Returns the names in capital letters, such as `"NORTH"`. Other methods ignore the difference.

### setOutput

```lua
setOutput(side: string, on: boolean)
```

Turn the redstone signal of a side on (at full strength) or off.

**Parameters**

- `side` (`string`): A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.
- `on` (`boolean`): Whether to give a signal.

### getOutput

```lua
getOutput(side: string): boolean
```

Check whether the integrator gives a redstone signal on a side.

**Parameters**

- `side` (`string`): A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.

**Returns** `boolean`

### getInput

```lua
getInput(side: string): boolean
```

Check whether a side receives a redstone signal.

**Parameters**

- `side` (`string`): A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.

**Returns** `boolean`

### setAnalogOutput

```lua
setAnalogOutput(side: string, strength: integer)
```

Set the strength of the redstone signal of a side.

**Parameters**

- `side` (`string`): A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.
- `strength` (`integer`): The strength of the signal, from 0 to 15.

Gives the error "Power out of range" for any other number.

### getAnalogOutput

```lua
getAnalogOutput(side: string): integer
```

Get the strength of the redstone signal that the integrator gives on a side.

**Parameters**

- `side` (`string`): A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.

**Returns** `integer`

### getAnalogInput

```lua
getAnalogInput(side: string): integer
```

Get the strength of the redstone signal a side receives.

**Parameters**

- `side` (`string`): A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.

**Returns** `integer`

Returns the strength of the signal, from 0 to 15.

### setBundledOutput

```lua
setBundledOutput(side: string, colours: integer)
```

Set the bundled cable signal of a side.

**Parameters**

- `side` (`string`): A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.
- `colours` (`integer`): The colours which are on, as used by [`colours`](https://tweaked.cc/module/colors.html).

Bundled signals work between redstone integrators and computers, and with mods which add bundled cables.

```lua
local integrator = peripheral.find("redstone_integrator")
integrator.setBundledOutput("up", colours.combine(colours.red, colours.blue))
```

### getBundledOutput

```lua
getBundledOutput(side: string): integer
```

Get the bundled cable signal that the integrator gives on a side.

**Parameters**

- `side` (`string`): A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.

**Returns** `integer`

### getBundledInput

```lua
getBundledInput(side: string): integer
```

Get the bundled cable signal a side receives.

**Parameters**

- `side` (`string`): A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.

**Returns** `integer`

### testBundledInput

```lua
testBundledInput(side: string, colours: integer): boolean
```

Check whether a side receives all of the given colours of a bundled cable signal.

**Parameters**

- `side` (`string`): A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.
- `colours` (`integer`): The colours to check. All of them have to be on.

**Returns** `boolean`

---

[← Manipulator Mk II](manipulator-mark-2.md) | [Index](../README.md) | [Methods of all modules →](../reference/modules.md)
