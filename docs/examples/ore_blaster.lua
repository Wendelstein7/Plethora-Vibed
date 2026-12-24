-- Shoots all ores around it with a laser, so you only have to pick up what drops.
-- Needs a manipulator with a block scanner and a frickin' laser beam. It breaks everything that is in the way!
local manipulator = peripheral.find("manipulator") or error("No manipulator found", 0)

local function isThere(ore)
  return manipulator.getBlockMeta(ore.x, ore.y, ore.z).name == ore.name
end

for _, ore in ipairs(manipulator.scan()) do
  if ore.name:find("_ore$") then
    local yaw = math.deg(math.atan2(-ore.x, ore.z))
    local pitch = math.deg(-math.atan2(ore.y, math.sqrt(ore.x ^ 2 + ore.z ^ 2)))

    local shots = 0
    while isThere(ore) and shots < 10 do
      manipulator.fire(yaw, pitch, 5)
      shots = shots + 1
      sleep(0.5) -- Give the laser some time to get there
    end
    print(isThere(ore) and "Could not reach " .. ore.name or "Got " .. ore.name)
  end
end
