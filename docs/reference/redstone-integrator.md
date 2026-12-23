---
title: Redstone integrator
description: Read and give redstone signals on all sides.
---

<!-- Generated from the code and docs/notes. Run ./gradlew generateDocs after changing either. -->

# Redstone integrator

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

```lua
getSides(): string[]
```

Get the names of all sides.

**Returns** `string[]`

Returns the names in capital letters, such as `"NORTH"`. Other methods ignore the difference.

## setOutput

```lua
setOutput(side: string, on: boolean)
```

Turn the redstone signal of a side on (at full strength) or off.

**Parameters**

- `side` (`string`): A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.
- `on` (`boolean`): Whether to give a signal.

## getOutput

```lua
getOutput(side: string): boolean
```

Get whether we are giving a redstone signal on a side.

**Parameters**

- `side` (`string`): A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.

**Returns** `boolean`

## getInput

```lua
getInput(side: string): boolean
```

Get whether a side receives a redstone signal.

**Parameters**

- `side` (`string`): A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.

**Returns** `boolean`

## setAnalogOutput

```lua
setAnalogOutput(side: string, strength: integer)
```

Set the strength of the redstone signal of a side.

**Parameters**

- `side` (`string`): A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.
- `strength` (`integer`): The strength of the signal, from 0 to 15.

Errors with "Power out of range" for any other number.

## getAnalogOutput

```lua
getAnalogOutput(side: string): integer
```

Get the strength of the redstone signal we are giving on a side.

**Parameters**

- `side` (`string`): A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.

**Returns** `integer`

## getAnalogInput

```lua
getAnalogInput(side: string): integer
```

Get the strength of the redstone signal a side receives.

**Parameters**

- `side` (`string`): A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.

**Returns** `integer`

Returns the strength of the signal, from 0 to 15.

## setBundledOutput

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

## getBundledOutput

```lua
getBundledOutput(side: string): integer
```

Get the bundled cable signal we are giving on a side.

**Parameters**

- `side` (`string`): A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.

**Returns** `integer`

## getBundledInput

```lua
getBundledInput(side: string): integer
```

Get the bundled cable signal a side receives.

**Parameters**

- `side` (`string`): A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.

**Returns** `integer`

## testBundledInput

```lua
testBundledInput(side: string, colours: integer): boolean
```

Get whether a side receives all of the given colours of a bundled cable signal.

**Parameters**

- `side` (`string`): A direction, such as `"north"`, `"up"` or `"down"`. `"top"` and `"bottom"` work as well.
- `colours` (`integer`): The colours to check. All of them have to be on.

**Returns** `boolean`
