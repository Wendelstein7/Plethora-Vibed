-- Shoots all ores around it with a laser, so you only have to pick up what drops.
-- Needs a manipulator with a block scanner and a frickin' laser beam. It breaks everything that is in the way!

-- A manipulator has the methods of all its modules: scan is from the scanner, and fire is from the laser
local manipulator = peripheral.find("manipulator") or error("No manipulator found", 0)

-- Checks whether an ore is still there, by looking at that one block again.
-- Input: ore, a block from scan(). Output: true if it is still there, and false if it is gone.
local function isThere(ore)
  return manipulator.getBlockMeta(ore.x, ore.y, ore.z).name == ore.name
end

for _, ore in ipairs(manipulator.scan()) do
  if ore.name:find("_ore$") then -- The $ means: the end of the name
    -- The laser needs a direction, but we have a position. Turn that into two angles, in degrees.
    -- Yaw is the direction around the manipulator: 0 is south, and 90 is west.
    local yaw = math.deg(math.atan2(-ore.x, ore.z))
    -- Pitch is how far up or down: -90 is up, and 90 is down. math.sqrt gives the distance over the ground.
    local pitch = math.deg(-math.atan2(ore.y, math.sqrt(ore.x ^ 2 + ore.z ^ 2)))

    -- One shot may not be enough if there are other blocks in the way. Give up after 10 shots.
    local shots = 0
    while isThere(ore) and shots < 10 do
      manipulator.fire(yaw, pitch, 5) -- 5 is the highest potency
      shots = shots + 1
      sleep(0.5) -- Give the laser some time to get there
    end
    print(isThere(ore) and "Could not reach " .. ore.name or "Got " .. ore.name)
  end
end
