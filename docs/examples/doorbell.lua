-- Tells you which players and mobs come and go.
-- Needs an entity sensor, in anything it fits in.

-- Look for the sensor in a manipulator, then in a turtle or pocket computer, and then in a neural interface
local sensor = peripheral.find("manipulator") or peripheral.find("plethora:sensor") or peripheral.wrap("back")
if not sensor or not sensor.sense then error("This program needs an entity sensor", 0) end

local RANGE = 5 -- In blocks

-- Everybody who was here the last time we looked. The key is the ID of the entity, and the value is its name.
local present = {}

while true do
  local seen = {} -- The same as "present", but for this time

  -- sense() returns a list of all entities nearby. These are players and mobs, but also items on the ground.
  for _, entity in ipairs(sensor.sense()) do
    -- x, y and z tell how far away the entity is in each direction. Together, they give the distance in a straight line.
    local distance = math.sqrt(entity.x ^ 2 + entity.y ^ 2 + entity.z ^ 2)
    if distance <= RANGE and entity.key ~= "minecraft:item" then
      -- Two cows have the same name, but never the same ID. So use the ID to recognise them.
      seen[entity.id] = entity.displayName
      if not present[entity.id] then print(entity.displayName .. " is here") end
    end
  end

  -- Who was here the last time, but is not here now?
  for id, name in pairs(present) do
    if not seen[id] then print(name .. " has left") end
  end

  present = seen -- Remember this for the next time
  sleep(0.5)
end
