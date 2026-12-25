<!-- Generated from the code and src/docs/kinetic.md. Run ./gradlew generateDocs after changing either. -->

[Plethora: Vibed docs](../README.md) › [Items and blocks](README.md) › Kinetic augment

# Kinetic augment

<img src="../images/items/module_kinetic.png" alt="Kinetic augment" width="96">

The kinetic augment moves your body for you, and lets a turtle use items like a player.

## Features

| Name of the item | Name of the module | Stacks up to |
| --- | --- | --- |
| `plethora:module_kinetic` | `plethora:kinetic` | 16 |

- In a **neural interface** or **pocket computer** it can launch you into the air, turn your head, and use or swing what you are holding.
- In a **turtle** it can use any item on the block or entity in front of it, such as shears on a sheep or a bucket on a cow.
  It can also attack with a sword, or dig with any tool in its inventory. Low blocks work too, such as a lever on the ground.

![A turtle in front of a sheep it has just sheared](../images/pages/kinetic.png)

## Crafting

![Recipe: Redstone Dust, Gold Ingot, Piston, Any potion of leaping](../images/recipes/module_kinetic.png)

The rows of the crafting grid, from top to bottom:

1. Redstone Dust, Gold Ingot, Redstone Dust
2. Piston, Any potion of leaping, Piston
3. Redstone Dust, Gold Ingot, Redstone Dust

The potion can be a splash or lingering potion, and of any strength or duration.

## Where it fits

| Place | Slot | What it adds |
| --- | --- | --- |
| [Manipulator](../items/manipulator-mark-1.md) | Any slot | Nothing |
| [Neural interface](../items/neural-interface.md) | Any of the five module slots | [`launch`](#launch), [`look`](#look), [`swing`](#swing), [`use`](#use) |
| Turtle | Left or right upgrade | [`swing`](#swing), [`use`](#use) |
| Pocket computer | Back or top upgrade | [`launch`](#launch), [`look`](#look), [`swing`](#swing), [`use`](#use) |

## Example

Lets a turtle shear a sheep each time its wool has grown back.

```lua
-- Shears the sheep in front of a turtle, and keeps the wool.
-- Needs a turtle with a kinetic augment, and shears in its first slot.
-- Keep the sheep in a pen of a single block, with walls of two blocks high. Also put a block on top of the turtle. The wool
-- jumps out of reach otherwise.

-- In a turtle, each module is a peripheral with its own name
local kinetic = peripheral.find("plethora:kinetic") or error("This turtle has no kinetic augment", 0)

while true do
  -- The kinetic augment uses the item in the selected slot, so select the shears
  turtle.select(1)
  -- Shears break after some time. Then the slot is empty, and the program stops.
  if turtle.getItemCount() == 0 then error("The shears are gone", 0) end

  -- This is the same as a right-click by a player
  kinetic.use() -- Does nothing if there is no sheep, or if it has no wool
  sleep(1) -- Wait for the wool to land

  -- suck() picks up one stack of items, and returns false if there is nothing left. So repeat it until then.
  local found = false
  while turtle.suck() do found = true end
  if found then print("Got some wool") end
  sleep(2) -- The sheep has to eat grass before it has wool again
end
```

[Open this program as a file](../examples/wool_farm.lua)

For yourself, there is a [jetpack](../examples/README.md#jetpack).

## Lua methods

The [methods of all modules](../reference/modules.md) are available as well.

### launch

```lua
launch(yaw: number, pitch: number, power: number)
```

Launch yourself in a direction.

**Parameters**

- `yaw` (`number`): The [horizontal direction](../guide/scanner-and-sensor.md#directions) in degrees: 0 is south, 90 is west, 180 is north and -90 is east.
- `pitch` (`number`): The [vertical direction](../guide/scanner-and-sensor.md#directions) in degrees: -90 is up, 0 is straight ahead and 90 is down.
- `power` (`number`): How hard to launch, from 0 to 4.

Not available in a turtle. This costs 10 [energy](../guide/energy.md) for each unit of power. If you
launch yourself upwards while you fall, you take less fall damage, or none.

```lua
-- Jump high
peripheral.wrap("back").launch(0, -90, 2)
```

### look

```lua
look(yaw: number, pitch: number)
```

Look in a direction.

**Parameters**

- `yaw` (`number`): The [horizontal direction](../guide/scanner-and-sensor.md#directions) in degrees: 0 is south, 90 is west, 180 is north and -90 is east.
- `pitch` (`number`): The [vertical direction](../guide/scanner-and-sensor.md#directions) in degrees: -90 is up, 0 is straight ahead and 90 is down.

Not available in a turtle.

### use

```lua
use([duration: integer[, hand: string]]): boolean, string|nil
```

Right click with the item you are holding. Returns whether this did something, and what it was used on.

**Parameters**

- `duration` (`integer`, optional): How long to hold the button, in ticks (1/20 of a second). This is needed for things such as bows. 0 by default.
- `hand` (`string`, optional): Either `"main"` or `"off"`. The main hand by default. Turtles do not have this argument, and always use the selected slot.

**Returns** `boolean`, `string` or `nil`

The second value is `"block"`, `"entity"` or `"item"`, depending on what it was used on.

```lua
-- Till the ground in front of a turtle
turtle.select(1) -- With a hoe in slot 1
local ok, what = peripheral.find("plethora:kinetic").use()
print(ok, what)
```

Turtles can shoot as well. A bow is at its strongest after 20 ticks, and the arrows can be in any slot:

```lua
turtle.select(1) -- With a bow in slot 1
peripheral.find("plethora:kinetic").use(20)
```

To cancel the shot, select another slot before the time is over. A crossbow has to be held for 25 ticks to load it, and
is fired by using it again. Turtles cannot eat or drink.

### swing

```lua
swing(): boolean, string|nil
```

Left click with the item in your main hand. Returns whether this did something, and what it was used on.

**Returns** `boolean`, `string` or `nil`

The second value is `"block"` or `"entity"`, or the reason why nothing happened.

- **Turtles** hit the entity in front of them, or dig the block. Hard blocks need several calls, so keep going until the
  block is gone.
- **Players** only hit entities.

---

[← Frickin' laser beam](laser.md) | [Index](../README.md) | [Overlay glasses →](glasses.md)
