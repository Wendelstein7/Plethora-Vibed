<!-- Generated from the code and src/docs/keyboard.md. Run ./gradlew generateDocs after changing either. -->

[Plethora: Vibed docs](../README.md) › [Items and blocks](README.md) › Keyboard

# Keyboard

<img src="../images/items/module_keyboard.png" alt="Keyboard" width="96">

The keyboard sends what you type to a computer: your neural interface while you walk around, or any other computer from
a distance.

## Features

| Name of the item | Name of the module | Stacks up to |
| --- | --- | --- |
| `plethora:module_keyboard` | `plethora:keyboard` | 16 |

- **Right-click a computer** up to 32 blocks away to type on it. Press Escape to stop. If the computer is
  close, sneak while you right-click. Otherwise, you open its screen.
  This does not work on land where another mod does not let you use computers.
- **In a neural interface**, your programs get everything you type while no screen is open.

![A stopwatch on the screen, which is controlled with the keyboard](../images/pages/keyboard.png)

## Crafting

![Recipe: Networking Cable, Stone, Iron Ingot](../images/recipes/module_keyboard.png)

The rows of the crafting grid, from top to bottom:

1. *empty*, *empty*, Networking Cable
2. Stone, Stone, Iron Ingot
3. Stone, Stone, Stone

## Where it fits

| Place | Slot | What it adds |
| --- | --- | --- |
| [Manipulator](../items/manipulator-mark-1.md) | Any slot | Nothing |
| [Neural interface](../items/neural-interface.md) | Any of the five module slots | [Events](#events) for the keys you press |
| Turtle | Does not fit |  |
| Pocket computer | Back or top upgrade | [Events](#events) for the keys you press |

## Example

A stopwatch on your screen, which also needs [overlay glasses](../items/glasses.md).

```lua
-- A stopwatch on your screen: press K to start and stop, and L to reset.
-- Needs a keyboard and overlay glasses.
local canvas = peripheral.wrap("back").canvas()
canvas.clear() -- Remove what other programs left on the screen
local text = canvas.addText({ 8, 8 }, "0.0", 0xFFFFFFFF, 2) -- Position, text, colour (white) and size

-- "total" is the time from before the last start, in seconds.
-- "started" is the moment of the last start, or nil if the stopwatch does not run.
local total, started = 0, nil

-- Calculates the time to show.
-- Output: the time in seconds. While the stopwatch runs, this includes the time since the last start.
local function elapsed()
  return total + (started and os.clock() - started or 0)
end

-- parallel runs both functions at the same time. While one of them waits, the other one continues.
parallel.waitForAny(function()
  -- The first function waits for keys
  while true do
    -- "held" is true if you keep a key pressed. Ignore that for K, or the stopwatch starts and stops all the time.
    local _, key, held = os.pullEvent("key")
    if key == keys.k and not held then
      total = elapsed() -- Save the time first, because "started" changes on the next line
      started = not started and os.clock() or nil -- Start if it was stopped, and stop if it was started
    elseif key == keys.l then
      total, started = 0, nil
    end
  end
end, function()
  -- The second function shows the time, ten times per second
  while true do
    text.setText(("%.1f"):format(elapsed())) -- %.1f gives one digit after the point
    text.setColour(started and 0x80FF80FF or 0xFFFFFFFF) -- Green while it runs, and white if not
    sleep(0.1)
  end
end)
```

[Open this program as a file](../examples/stopwatch.lua)

Another program with a keyboard is the [jetpack](../examples/README.md#jetpack).

## Lua methods

The keyboard has no methods of its own. The [methods of all modules](../reference/modules.md) are available, such as
`hasModule` to check that there is a keyboard.

## Events

These are the same [events](https://tweaked.cc/event/key.html) as when typing on a normal computer:

| Event | Values |
| --- | --- |
| `key` | The key, and whether it is being held down |
| `key_up` | The key |
| `char` | The character you typed |

```lua
while true do
  local _, key, held = os.pullEvent("key")
  if key == keys.g and not held then print("You pressed G") end
end
```

- Your keys also keep doing what they normally do in Minecraft, so choose keys that you do not use for anything else.
- If you release a key while a screen is open, your program gets no `key_up` event. It may then think that you still hold
  the key.

---

[← Overlay glasses](glasses.md) | [Index](../README.md) | [Clock →](clock.md)
