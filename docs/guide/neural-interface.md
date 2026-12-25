[Plethora: Vibed docs](../README.md) › [Guides](README.md) › Using a neural interface

# Using a neural interface

A neural interface is a computer which you wear. It keeps running while you walk around, which makes it perfect for
programs that show or do something all the time.

## Putting it on

Hold the neural interface and **right-click** to put it on. Only players can wear one.

- It goes in your **helmet slot**. You cannot wear a helmet at the same time.
- If you have [Trinkets Updated](https://modrinth.com/mod/trinkets-updated), it goes in the **face slot**. You can then also wear a helmet.

> [!WARNING]
> Take off your neural interface before you remove Trinkets Updated. If you do not, the game deletes it. Read
> [how to remove Trinkets Updated safely](#adding-or-removing-trinkets-updated).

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

Your keys also keep doing what they normally do in Minecraft. Choose keys that you do not use for anything else, or change
the controls of Minecraft.

If you release a key while a screen is open, your program gets no `key_up` event. It may then think that you still hold
the key.

You can also use the keyboard without a neural interface. Right-click any computer up to 32 blocks away to type on it.
If the computer is close, sneak while you right-click. Otherwise, you open its screen.

## When programs stop

A program gets an error when something that it uses is no longer there:

| Message | Meaning |
| --- | --- |
| The entity is no longer there | You died, or have left the game. The program has to get everything from `peripheral.wrap` again. |
| The plethora:… module has been removed | You took out a module. |
| A module has changed | You changed the modules while using an object such as a canvas. |
| This object has been removed | You used a canvas object after `remove` or `clear`. |

To keep going after dying, start your program in a loop:

```lua
while true do
  shell.run("my_program") -- This also shows the error, if there is one
  print("The program stopped. Starting it again...")
  sleep(1)
end
```

## Adding or removing Trinkets Updated

Trinkets Updated is optional. You can add it to a world at any time, or remove it.

### To add it

1. Install Trinkets Updated on the server and for all players. A player without it cannot join the server.
2. Start the game. A neural interface in your helmet slot continues to work.
3. To move it to the face slot, take it off. Then hold it and right-click.

### To remove it

> [!WARNING]
> Do steps 1 and 2 first. If you do not, the game deletes your neural interface and its modules. You cannot get them back.

1. Take off your neural interface.
2. Put it in your inventory or in a chest. On a server, **all** players must do this.
3. Stop the game or the server. Make a backup of the world.
4. Remove Trinkets Updated.
5. Start the game. Hold the neural interface and right-click to put it in your helmet slot.

In a singleplayer world, the game shows the message "Missing content detected!" at step 5:

- If you did steps 1 and 2, select **I Know What I'm Doing!** to open the world.
- If you did not, select **Cancel**. Your neural interface is still safe at that moment. Install Trinkets Updated again, and
  start at step 1.

A server does **not** show this message.

---

[← Scanner and sensor](scanner-and-sensor.md) | [Index](../README.md) | [Drawing with glasses →](glasses.md)
