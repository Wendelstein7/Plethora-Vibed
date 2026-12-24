-- Digs a tunnel in front of a turtle, and collects what it finds.
-- Needs a turtle with a frickin' laser beam and some fuel.
local LENGTH = 8
local YAW = 0 -- The direction the turtle looks in: 0 is south, 90 is west, 180 is north and 270 is east

local laser = peripheral.find("plethora:laser") or error("This turtle has no laser", 0)

local dug, tries = 0, 0
while dug < LENGTH do
  if turtle.detect() then
    tries = tries + 1
    if tries > 10 then error("This block is too hard", 0) end
    laser.fire(YAW, 0, 5) -- Goes through three blocks of stone
    sleep(0.25)
  elseif turtle.forward() then
    dug, tries = dug + 1, 0
    while turtle.suck() or turtle.suckDown() do end
  else
    error("Can't move: " .. (turtle.getFuelLevel() == 0 and "out of fuel" or "something is in the way"), 0)
  end
end
print("Dug " .. dug .. " blocks")
