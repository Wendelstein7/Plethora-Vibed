> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [Keyboard](../../docs/items/keyboard.md).

The keyboard sends what you type to a computer: your neural interface while you walk around, or any other computer from
a distance.

## Features
- **Right-click a computer** up to 32 blocks away to type on it. Press Escape to stop. If the computer is
  close, sneak while you right-click. Otherwise, you open its screen.
  This does not work on land where another mod does not let you use computers.
- **In a neural interface**, your programs get everything you type while no screen is open.

![A stopwatch on the screen, which is controlled with the keyboard](../../docs/images/pages/keyboard.png)

## Crafting

## Where it fits

## Example
A stopwatch on your screen, which also needs [overlay glasses](../../docs/items/glasses.md).

[stopwatch.lua](../../docs/examples/stopwatch.lua)

Another program with a keyboard is the [jetpack](../../docs/examples/README.md#jetpack).

## Lua methods
The keyboard has no methods of its own. The [methods of all modules](../../docs/reference/modules.md) are available, such as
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
