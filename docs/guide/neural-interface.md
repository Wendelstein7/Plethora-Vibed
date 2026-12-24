[Plethora: Vibed docs](../README.md) › [Guides](README.md) › Using a neural interface

# Using a neural interface

A neural interface is a computer which you wear. It keeps running while you walk around, which makes it perfect for
programs that show or do something all the time.

## Putting it on

Right-click while holding the neural interface to put it on. It goes in the face slot of
[Trinkets Updated](https://modrinth.com/mod/trinkets-updated), next to your helmet.

To open its screen, right-click with a **neural connector**.

## Modules and peripherals

On the right of the screen are the slots of the neural interface. The button below them switches between two views:

- **Peripherals**: speakers and wireless modems, on the top, bottom, left, right or front.
- **Modules**: five slots for any [modules](../guide/getting-started.md#the-modules) of Plethora.

All modules together are one peripheral on the **back**:

```lua
local ni = peripheral.wrap("back")
if not ni then error("There are no modules in this neural interface", 0) end

print("Hello " .. (ni.getName and ni.getName() or "stranger"))
```

Peripherals are on the side of their slot. This opens a modem at the bottom:

```lua
rednet.open("bottom")
rednet.broadcast("Hello from my head!")
```

## Starting by itself

The neural interface starts your `startup.lua` when you put it on or join the game, just like any other computer. As a
canvas remembers its contents, most programs begin by clearing it:

```lua
local ni = peripheral.wrap("back")
ni.canvas().clear()
ni.canvas3d().clear()
```

## Typing

With a **keyboard** in one of the module slots, the computer gets everything you type while no screen is open. These are
the usual events of CC: Tweaked: `key`, `key_up` and `char`.

```lua
while true do
  local _, key = os.pullEvent("key")
  if key == keys.g then print("You pressed G") end
end
```

Your keys also keep doing what they normally do in Minecraft. Choose keys that you don't use for anything else, or change
the controls of Minecraft.

A key which you release while a screen is open does not give a `key_up` event.

You can also use the keyboard without a neural interface. Right-click any computer up to 32 blocks away to type on it.
Sneak while doing so if the computer is close.

## When programs stop

A program gets an error if something it uses goes away:

| Message | Meaning |
| --- | --- |
| The entity is no longer there | You died, or have left the game. The program has to get everything from `peripheral.wrap` again. |
| The plethora:… module has been removed | You took out a module. |
| A module has changed | You changed the modules while using an object such as a canvas. |
| This object has been removed | You used a canvas object after `remove` or `clear`. |

To keep going after dying, start your program in a loop:

```lua
while true do
  local ok, err = pcall(shell.run, "my_program")
  print(ok, err)
  sleep(1)
end
```

---

[← Scanner and sensor](scanner-and-sensor.md) | [Index](../README.md) | [Drawing with glasses →](glasses.md)
