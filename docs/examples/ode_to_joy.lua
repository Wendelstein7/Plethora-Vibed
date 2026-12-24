-- Plays the Ode to Joy, by Ludwig van Beethoven.
-- Needs a note block: as a module in anything it fits in, or as a block next to the computer.
local notes = peripheral.find("manipulator") or peripheral.find("minecraft:note_block") or peripheral.wrap("back")
if not notes or not notes.playNote then error("This program needs a note block", 0) end

local PITCHES = { C = 6, D = 8, E = 10, F = 11, G = 13 }
local BEAT = 0.4

-- Each note, and how many beats it takes
local function play(melody)
  for note, beats in melody:gmatch("(%a)([%d.]*)") do
    -- Notes which are played right after each other sound at the same time
    notes.playNote("harp", PITCHES[note])
    notes.playNote("bass", PITCHES[note], 1)
    sleep((tonumber(beats) or 1) * BEAT)
  end
end

play("E E F G G F E D C C D E E1.5 D0.5 D2")
play("E E F G G F E D C C D E D1.5 C0.5 C2")
