---
title: Kinetic augment
description: Move, attack and use items, as a player or turtle.
---

<!-- Generated from the code and docs/notes. Run ./gradlew generateDocs after changing either. -->

# Kinetic augment

The kinetic augment moves your body for you. It works in a neural interface and in a turtle, with different methods.

## launch

```lua
launch(yaw: number, pitch: number, power: number)
```

Launch yourself in a direction.

**Parameters**

- `yaw` (`number`): The [horizontal direction](../guide/scanner-and-sensor.md#directions) in degrees: 0 is south, 90 is west, 180 is north and -90 is east.
- `pitch` (`number`): The [vertical direction](../guide/scanner-and-sensor.md#directions) in degrees: -90 is up, 0 is straight ahead and 90 is down.
- `power` (`number`): How hard to launch, from 0 to 4.

Only in a neural interface. This costs 10 [energy](../guide/energy.md) for each unit of power. You fall more softly if you
launch yourself upwards while falling.

```lua
-- Jump high
peripheral.wrap("back").launch(0, -90, 2)
```

## look

```lua
look(yaw: number, pitch: number)
```

Look in a direction.

**Parameters**

- `yaw` (`number`): The [horizontal direction](../guide/scanner-and-sensor.md#directions) in degrees: 0 is south, 90 is west, 180 is north and -90 is east.
- `pitch` (`number`): The [vertical direction](../guide/scanner-and-sensor.md#directions) in degrees: -90 is up, 0 is straight ahead and 90 is down.

Only in a neural interface.

## use

```lua
use([duration: integer[, hand: string]]): boolean, string|nil
```

Right click with the item you are holding. Returns whether this did something, and what it was used on.

**Parameters**

- `duration` (`integer`, optional): How long to hold the button, in ticks (1/20th of a second). This is needed for things such as bows. 0 by default.
- `hand` (`string`, optional): Either `"main"` or `"off"`. The main hand by default. Turtles do not have this argument, and always use the selected slot.

**Returns** `boolean`, `string` or `nil`

The second value is `"block"`, `"entity"` or `"item"`, depending on what it was used on.

```lua
-- Till the ground in front of a turtle
turtle.select(1) -- With a hoe in slot 1
local ok, what = peripheral.find("plethora:kinetic").use()
print(ok, what)
```

Turtles can not use items which have to be held, such as bows.

## swing

```lua
swing(): boolean, string|nil
```

Left click with the item in your main hand. Returns whether this did something, and what it was used on.

**Returns** `boolean`, `string` or `nil`

The second value is `"block"` or `"entity"`, or the reason why nothing happened.

- **Turtles** hit the entity in front of them, or dig the block. Hard blocks need several calls, so keep going until the
  block is gone.
- **Players** only hit entities.
