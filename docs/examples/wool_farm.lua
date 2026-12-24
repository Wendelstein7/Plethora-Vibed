-- Shears the sheep in front of a turtle, and keeps the wool.
-- Needs a turtle with a kinetic augment, and shears in its first slot.
-- Keep the sheep in a pen of a single block, with walls of two blocks high. Also put a block on top of the turtle. The wool
-- jumps out of reach otherwise.
local kinetic = peripheral.find("plethora:kinetic") or error("This turtle has no kinetic augment", 0)

while true do
  turtle.select(1)
  if turtle.getItemCount() == 0 then error("The shears are gone", 0) end

  kinetic.use() -- Does nothing if there is no sheep, or if it has no wool
  sleep(1) -- Wait for the wool to land

  local found = false
  while turtle.suck() do found = true end
  if found then print("Got some wool") end
  sleep(2)
end
