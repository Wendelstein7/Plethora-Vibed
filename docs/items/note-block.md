<!-- Generated from the code and src/docs/note-block.md. Run ./gradlew generateDocs after changing either. -->

[Plethora: Vibed docs](../README.md) › [Items and blocks](README.md) › Note block

# Note block

<img src="../images/items/note_block.png" alt="Note block" width="96">

A normal note block lets a computer play notes, as well as any other sound of the game.

## Features

| Name of the item | Name of the module | Stacks up to |
| --- | --- | --- |
| `minecraft:note_block` | `minecraft:note_block` | 64 |

- **Use it as a block as well:** put a note block next to a computer or on a wired network. It has the same methods, and its
  type is `minecraft:note_block`. You can still play it by hand.
- Everybody nearby hears the sounds. They come from the module, so from you if it is in your neural interface.
- **Right-click a manipulator** with a note block to put it in. Sneak to place it on top as a block instead.
- It can play 8 sounds in each tick (1/20 of a second). If there are more, the extra sounds play in the next ticks. The program waits
  for them. The owner of a server can change this number in `config/plethora.hocon`.

![Notes come out of a note block next to a computer](../images/pages/note-block.png)

## Crafting

![Recipe: Any planks, Redstone Dust](../images/recipes/note_block.png)

The rows of the crafting grid, from top to bottom:

1. Any planks, Any planks, Any planks
2. Any planks, Redstone Dust, Any planks
3. Any planks, Any planks, Any planks

This is Minecraft's own recipe.

## Where it fits

| Place | Slot | What it adds |
| --- | --- | --- |
| [Manipulator](../items/manipulator-mark-1.md) | Any slot | [`playNote`](#playnote), [`playSound`](#playsound) |
| [Neural interface](../items/neural-interface.md) | Any of the five module slots | [`playNote`](#playnote), [`playSound`](#playsound) |
| Turtle | Left or right upgrade | [`playNote`](#playnote), [`playSound`](#playsound) |
| Pocket computer | Back or top upgrade | [`playNote`](#playnote), [`playSound`](#playsound) |

## Example

Plays a well-known melody.

```lua
-- Plays the Ode to Joy, by Ludwig van Beethoven.
-- Needs a note block: as a module in anything it fits in, or as a block next to the computer.

-- Look for a manipulator, then for a note block (also in a turtle or pocket computer), and then in a neural interface
local notes = peripheral.find("manipulator") or peripheral.find("minecraft:note_block") or peripheral.wrap("back")
if not notes or not notes.playNote then error("This program needs a note block", 0) end

-- The pitch of each note. A note block has pitches from 0 to 24, and 0 is a low F sharp.
local PITCHES = { C = 6, D = 8, E = 10, F = 11, G = 13 }
local BEAT = 0.4 -- How long one beat takes, in seconds

-- Plays a melody, and waits until it is done.
-- Input: melody, a text with notes. A number after a note is how many beats it takes. Without a number, it takes one.
local function play(melody)
  -- This pattern finds each letter (%a), and the number after it. If there is no number, "beats" is an empty text.
  for note, beats in melody:gmatch("(%a)([%d.]*)") do
    -- Notes which are played right after each other sound at the same time
    notes.playNote("harp", PITCHES[note])
    notes.playNote("bass", PITCHES[note], 1) -- The last number is the volume. This is less loud than the harp.
    -- tonumber returns nil for an empty text, and then we use 1
    sleep((tonumber(beats) or 1) * BEAT)
  end
end

play("E E F G G F E D C C D E E1.5 D0.5 D2")
play("E E F G G F E D C C D E D1.5 C0.5 C2")
```

[Open this program as a file](../examples/ode_to_joy.lua)

## Lua methods

The [methods of all modules](../reference/modules.md) are available as well.

Neither of these wait for the sound to end. Sounds which are played right after each other are heard at the same time, so use
`sleep` in between to play a melody.

### playNote

```lua
playNote(instrument: string|integer, pitch: integer[, volume: number])
```

Play a note, like a note block does.

**Parameters**

- `instrument` (`string|integer`): The name of an instrument, or its number starting at 0.
- `pitch` (`integer`): From 0 to 24. Each step is a semitone, so 12 steps are an octave. 0 is a low F sharp.
- `volume` (`number`, optional): From 0.1 to 5. 3 by default, which is as loud as a normal note block. Higher volumes can be heard from further away.

These are some of the instruments, in the order of their numbers: `"harp"`, `"basedrum"`, `"snare"`, `"hat"`, `"bass"`,
`"flute"`, `"bell"`, `"guitar"`, `"chime"`, `"xylophone"`, `"iron_xylophone"`, `"cow_bell"`, `"didgeridoo"`, `"bit"`,
`"banjo"` and `"pling"`.

```lua
-- Play a chord
local notes = peripheral.find("minecraft:note_block")
notes.playNote("harp", 6)
notes.playNote("harp", 10)
notes.playNote("harp", 13)
```

Gives the error "Unknown instrument" if there is no such instrument, and "Pitch out of bounds" or "Volume out of bounds" for
numbers which are too low or high.

### playSound

```lua
playSound(sound: string[, pitch: number[, volume: number]])
```

Play any sound of the game.

**Parameters**

- `sound` (`string`): The name of a sound, such as `"minecraft:entity.cow.ambient"`. These are the same as for the `/playsound` command.
- `pitch` (`number`, optional): How fast and high it sounds, from 0 to 2. 1 by default, which is the normal speed.
- `volume` (`number`, optional): From 0.1 to 5. 1 by default. Higher volumes can be heard from further away.

```lua
peripheral.find("minecraft:note_block").playSound("minecraft:entity.cow.ambient")
```

Gives the error "No such sound" if it does not exist.

---

[← Daylight sensor](daylight-detector.md) | [Index](../README.md) | [Neural interface →](neural-interface.md)
