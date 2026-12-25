<!-- Generated from the code and src/docs/neural-interface.md. Run ./gradlew generateDocs after changing either. -->

[Plethora: Vibed docs](../README.md) › [Items and blocks](README.md) › Neural interface

# Neural interface

<img src="../images/items/neural_interface.png" alt="Neural interface" width="96">

A neural interface is a computer which you wear on your face. It keeps running while you walk around.
[The guide](../guide/neural-interface.md) explains how to use it.

## Features

| Name of the item | Stacks up to |
| --- | --- |
| `plethora:neural_interface` | 1 |

- It is an advanced computer with a colour screen, and runs all normal programs.
- It has five slots for modules, and five for speakers and wireless modems.
- It starts by itself when you put it on or join the game, so `startup.lua` always runs.
- Its files, name and modules stay in the item, also if you take it off or give it to somebody else.
- You can put it in a disk drive to read and change its files with another computer.

![A player who wears a neural interface](../images/pages/neural-interface.png)

## Crafting

![Recipe: Gold Ingot, Iron Ingot, Advanced Pocket Computer, Redstone Dust, Any wired modem](../images/recipes/neural_interface.png)

The rows of the crafting grid, from top to bottom:

1. *empty*, *empty*, Gold Ingot
2. Iron Ingot, Advanced Pocket Computer, Redstone Dust
3. *empty*, Gold Ingot, Any wired modem

The pocket computer has to be an advanced one. The neural interface keeps its files and name, and also its speaker or modem.

## Where it fits

Hold it and **right-click** to put it on. Only players can wear one.

- It goes in your **helmet slot**. You cannot wear a helmet at the same time.
- If you have [Trinkets Updated](https://modrinth.com/mod/trinkets-updated), it goes in the **face slot**. You can then also wear a helmet.

Open its screen with a [neural connector](../items/neural-connector.md) to see its own slots:

| Slots | For |
| --- | --- |
| Top, bottom, left, right and front | A speaker, wireless modem or ender modem |
| Five module slots | Any module of Plethora |

![The screen of a neural interface, with its module slots at the right](../images/pages/neural-interface-screen.png)

## Example

Warns you with a sound when your health is low. This uses both kinds of slots: a speaker as well as modules.

```lua
-- Beeps when your health is low, faster as it gets worse.
-- Needs a speaker, an introspection module and an entity sensor.
local neuralInterface = peripheral.wrap("back") -- All modules together
local speaker = peripheral.find("speaker") or error("There is no speaker", 0)
local WARN_BELOW = 8 -- Four hearts, as a heart is 2 health

local warned = false -- Whether we already printed the message. Without this, it is printed again at every beep.
while true do
  local health = neuralInterface.getMetaOwner().health
  if health > 0 and health < WARN_BELOW then -- Do not beep when you are dead
    -- %.1f is replaced by a number with one digit after the point
    if not warned then print(("Careful, you only have %.1f hearts left!"):format(health / 2)) end
    warned = true

    -- The values are: instrument, volume and pitch. The pitch goes from 0 to 24, so it is higher at a lower health.
    speaker.playNote("bell", 3, 24 - health)
    -- The lower your health, the shorter the wait until the next beep
    sleep(0.2 + health / 10)
  else
    warned = false -- You are safe again, so print the message the next time
    sleep(0.5)
  end
end
```

[Open this program as a file](../examples/low_health.lua)

## Lua methods

| Module | What it adds |
| --- | --- |
| [Overlay glasses](../items/glasses.md) | [`canvas`](../items/glasses.md#canvas), [`canvas3d`](../items/glasses.md#canvas3d) |
| [Introspection module](../items/introspection.md) | [`getEnder`](../items/introspection.md#getender), [`getEquipment`](../items/introspection.md#getequipment), [`getID`](../items/introspection.md#getid), [`getInventory`](../items/introspection.md#getinventory), [`getName`](../items/introspection.md#getname) |
| [Keyboard](../items/keyboard.md) | [Events](../items/keyboard.md#events) for the keys you press |
| [Kinetic augment](../items/kinetic.md) | [`launch`](../items/kinetic.md#launch), [`look`](../items/kinetic.md#look), [`swing`](../items/kinetic.md#swing), [`use`](../items/kinetic.md#use) |
| [Frickin' laser beam](../items/laser.md) | [`fire`](../items/laser.md#fire) |
| [Block scanner](../items/scanner.md) | [`getBlockMeta`](../items/scanner.md#getblockmeta), [`scan`](../items/scanner.md#scan) |
| [Entity sensor](../items/sensor.md) | [`getMetaByID`](../items/sensor.md#getmetabyid), [`getMetaByName`](../items/sensor.md#getmetabyname), [`sense`](../items/sensor.md#sense) |
| [Clock](../items/clock.md) | [`getCelestialAngle`](../items/clock.md#getcelestialangle), [`getDay`](../items/clock.md#getday), [`getMoonPhase`](../items/clock.md#getmoonphase), [`getTime`](../items/clock.md#gettime) |
| [Daylight sensor](../items/daylight-detector.md) | [`getBlockLight`](../items/daylight-detector.md#getblocklight), [`getSkyLight`](../items/daylight-detector.md#getskylight), [`getWeather`](../items/daylight-detector.md#getweather), [`hasSky`](../items/daylight-detector.md#hassky) |
| [Note block](../items/note-block.md) | [`playNote`](../items/note-block.md#playnote), [`playSound`](../items/note-block.md#playsound) |

Use these with `peripheral.wrap("back")`, which has the methods of all modules at once. Speakers and modems are on the side
of their slot, or use `peripheral.find`. The [methods of all modules](../reference/modules.md) are available as soon as
there is at least one module.

`getMetaOwner` is only available with an introspection module **and** an entity sensor.

---

[← Note block](note-block.md) | [Index](../README.md) | [Neural connector →](neural-connector.md)
