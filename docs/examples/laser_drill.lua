-- Digs a tunnel in front of a turtle, and collects what it finds.
-- Needs a turtle with a frickin' laser beam and some fuel.
local LENGTH = 8 -- How many blocks to go forward
local YAW = 0 -- The direction the turtle looks in: 0 is south, 90 is west, 180 is north and 270 is east

-- In a turtle, each module is a peripheral with its own name
local laser = peripheral.find("plethora:laser") or error("This turtle has no laser", 0)

-- "dug" is how far we are, and "tries" is how often we shot at the block in front of us
local dug, tries = 0, 0
while dug < LENGTH do
  if turtle.detect() then
    -- There is a block in the way, so shoot at it. Some blocks never break, such as bedrock. Stop after 10 shots.
    tries = tries + 1
    if tries > 10 then error("This block is too hard", 0) end
    -- The numbers are: yaw, pitch (0 is straight ahead) and potency. 5 is the highest potency.
    laser.fire(YAW, 0, 5) -- Goes through three blocks of stone
    sleep(0.25) -- Give the laser some time to hit the block
  elseif turtle.forward() then
    dug, tries = dug + 1, 0
    -- The laser drops the blocks as items. Pick them up, until there is nothing left in front of us or below us.
    while turtle.suck() or turtle.suckDown() do end
  else
    -- There is no block, but the turtle did not move. Tell the player why.
    error("Can't move: " .. (turtle.getFuelLevel() == 0 and "out of fuel" or "something is in the way"), 0)
  end
end
print("Dug " .. dug .. " blocks")
