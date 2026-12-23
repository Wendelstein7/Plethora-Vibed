The kinetic augment moves your body for you. It works in a neural interface and in a turtle, with different methods.

## launch
- `power`: How hard to launch, from 0 to 4.

Only in a neural interface. This costs 10 [energy](../guide/energy.md) for each unit of power. You fall more softly if you
launch yourself upwards while falling.

```lua
-- Jump high
peripheral.wrap("back").launch(0, -90, 2)
```

## look
Only in a neural interface.

## use
- `duration`: How long to hold the button, in ticks (1/20th of a second). This is needed for things such as bows. 0 by default.
- `hand`: Either `"main"` or `"off"`. The main hand by default. Turtles do not have this argument, and always use the selected slot.

The second value is `"block"`, `"entity"` or `"item"`, depending on what it was used on.

```lua
-- Till the ground in front of a turtle
turtle.select(1) -- With a hoe in slot 1
local ok, what = peripheral.find("plethora:kinetic").use()
print(ok, what)
```

Turtles can not use items which have to be held, such as bows.

## swing
The second value is `"block"` or `"entity"`, or the reason why nothing happened.

- **Turtles** hit the entity in front of them, or dig the block. Hard blocks need several calls, so keep going until the
  block is gone.
- **Players** only hit entities.
