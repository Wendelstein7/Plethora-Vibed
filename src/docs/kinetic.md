> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [Kinetic augment](../../docs/items/kinetic.md).

The kinetic augment moves your body for you, and lets a turtle use items like a player.

## Features
- In a **neural interface** or **pocket computer** it can launch you into the air, turn your head, and use or swing what you are holding.
- In a **turtle** it can use any item on the block or entity in front of it, such as shears on a sheep or a bucket on a cow.
  It can also attack with a sword, or dig with any tool in its inventory. Low blocks work too, such as a lever on the ground.

![A turtle in front of a sheep it has just sheared](../../docs/images/pages/kinetic.png)

## Crafting
The potion can be a splash or lingering potion, and of any strength or duration.

## Where it fits

## Example
Lets a turtle shear a sheep each time its wool has grown back.

[wool_farm.lua](../../docs/examples/wool_farm.lua)

For yourself, there is a [jetpack](../../docs/examples/README.md#jetpack).

## Lua methods
The [methods of all modules](../../docs/reference/modules.md) are available as well.

## launch
- `power`: How hard to launch, from 0 to 4.

Not available in a turtle. This costs 10 [energy](../../docs/guide/energy.md) for each unit of power. If you
launch yourself upwards while you fall, you take less fall damage, or none.

```lua
-- Jump high
peripheral.wrap("back").launch(0, -90, 2)
```

## look
Not available in a turtle.

## use
- `duration`: How long to hold the button, in ticks (1/20 of a second). This is needed for things such as bows. 0 by default.
- `hand`: Either `"main"` or `"off"`. The main hand by default. Turtles do not have this argument, and always use the selected slot.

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

## swing
The second value is `"block"` or `"entity"`, or the reason why nothing happened.

- **Turtles** hit the entity in front of them, or dig the block. Hard blocks need several calls, so keep going until the
  block is gone.
- **Players** only hit entities.
