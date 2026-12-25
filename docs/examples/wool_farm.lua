-- Shears the sheep in front of a turtle, and keeps the wool.
-- Needs a turtle with a kinetic augment, and shears in its first slot.
-- Keep the sheep in a pen of a single block, with walls of two blocks high. Also put a block on top of the turtle. The wool
-- jumps out of reach otherwise.

-- In a turtle, each module is a peripheral with its own name
local kinetic = peripheral.find("plethora:kinetic") or error("This turtle has no kinetic augment", 0)

while true do
  -- The kinetic augment uses the item in the selected slot, so select the shears
  turtle.select(1)
  -- Shears break after some time. Then the slot is empty, and the program stops.
  if turtle.getItemCount() == 0 then error("The shears are gone", 0) end

  -- This is the same as a right-click by a player
  kinetic.use() -- Does nothing if there is no sheep, or if it has no wool
  sleep(1) -- Wait for the wool to land

  -- suck() picks up one stack of items, and returns false if there is nothing left. So repeat it until then.
  local found = false
  while turtle.suck() do found = true end
  if found then print("Got some wool") end
  sleep(2) -- The sheep has to eat grass before it has wool again
end
