> [!WARNING]
> This is only a source file, and is not complete. Read the finished page instead: [Note block](../../docs/items/note-block.md).

A normal note block lets a computer play notes, as well as any other sound of the game.

## Features
- **Use it as a block as well:** put a note block next to a computer or on a wired network. It has the same methods, and its
  type is `minecraft:note_block`. You can still play it by hand.
- Everybody nearby hears the sounds. They come from the module, so from you if it is in your neural interface.
- **Right-click a manipulator** with a note block to put it in. Sneak to place it on top as a block instead.
- It can play 8 sounds in each tick (1/20 of a second). If there are more, the extra sounds play in the next ticks. The program waits
  for them. The owner of a server can change this number in `config/plethora.hocon`.

![Notes come out of a note block next to a computer](../../docs/images/pages/note-block.png)

## Crafting
This is Minecraft's own recipe.

## Where it fits

## Example
Plays a well-known melody.

[ode_to_joy.lua](../../docs/examples/ode_to_joy.lua)

## Lua methods
The [methods of all modules](../../docs/reference/modules.md) are available as well.

Neither of these wait for the sound to end. Sounds which are played right after each other are heard at the same time, so use
`sleep` in between to play a melody.

## playNote
- `instrument`: The name of an instrument, or its number starting at 0.
- `pitch`: From 0 to 24. Each step is a semitone, so 12 steps are an octave. 0 is a low F sharp.
- `volume`: From 0.1 to 5. 3 by default, which is as loud as a normal note block. Higher volumes can be heard from further away.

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

## playSound
- `sound`: The name of a sound, such as `"minecraft:entity.cow.ambient"`. These are the same as for the `/playsound` command.
- `pitch`: How fast and high it sounds, from 0 to 2. 1 by default, which is the normal speed.
- `volume`: From 0.1 to 5. 1 by default. Higher volumes can be heard from further away.

```lua
peripheral.find("minecraft:note_block").playSound("minecraft:entity.cow.ambient")
```

Gives the error "No such sound" if it does not exist.
