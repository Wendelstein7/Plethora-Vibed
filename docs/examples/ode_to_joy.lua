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
