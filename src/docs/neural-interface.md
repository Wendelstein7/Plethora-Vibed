> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [Neural interface](../../docs/items/neural-interface.md).

A neural interface is a computer which you wear on your face. It keeps running while you walk around.
[The guide](../../docs/guide/neural-interface.md) explains how to use it.

## Features
- It is an advanced computer with a colour screen, and runs all normal programs.
- It has five slots for modules, and five for speakers and wireless modems.
- It starts by itself when you put it on or join the game, so `startup.lua` always runs.
- Its files, name and modules stay in the item, also if you take it off or give it to somebody else.
- You can put it in a disk drive to read and change its files with another computer.

![A player who wears a neural interface](../../docs/images/pages/neural-interface.png)

## Crafting
The pocket computer has to be an advanced one. The neural interface keeps its files and name, and also its speaker or modem.

## Where it fits
Hold it and **right-click** to put it on. Only players can wear one.

- It goes in your **helmet slot**. You cannot wear a helmet at the same time.
- If you have [Trinkets Updated](https://modrinth.com/mod/trinkets-updated), it goes in the **face slot**. You can then also wear a helmet.

> [!WARNING]
> Take off your neural interface before you remove Trinkets Updated. If you do not, the game deletes it. Read
> [how to remove Trinkets Updated safely](../../docs/guide/neural-interface.md#adding-or-removing-trinkets-updated).

Open its screen with a [neural connector](../../docs/items/neural-connector.md) to see its own slots:

| Slots | For |
| --- | --- |
| Top, bottom, left, right and front | A speaker, wireless modem or ender modem |
| Five module slots | Any module of Plethora |

![The screen of a neural interface, with its module slots at the right](../../docs/images/pages/neural-interface-screen.png)

## Example
Warns you with a sound when your health is low. This uses both kinds of slots: a speaker as well as modules.

[low_health.lua](../../docs/examples/low_health.lua)

## Lua methods
Use these with `peripheral.wrap("back")`, which has the methods of all modules at once. Speakers and modems are on the side
of their slot, or use `peripheral.find`. The [methods of all modules](../../docs/reference/modules.md) are available as soon as
there is at least one module.

`getMetaOwner` is only available with an introspection module **and** an entity sensor.
