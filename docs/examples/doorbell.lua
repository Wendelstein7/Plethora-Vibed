-- Tells you which players and mobs come and go.
-- Needs an entity sensor, in anything it fits in.
local sensor = peripheral.find("manipulator") or peripheral.find("plethora:sensor") or peripheral.wrap("back")
if not sensor or not sensor.sense then error("This program needs an entity sensor", 0) end

local RANGE = 5
local present = {}

while true do
  local seen = {}
  for _, entity in ipairs(sensor.sense()) do
    local distance = math.sqrt(entity.x ^ 2 + entity.y ^ 2 + entity.z ^ 2)
    if distance <= RANGE and entity.key ~= "minecraft:item" then
      seen[entity.id] = entity.displayName
      if not present[entity.id] then print(entity.displayName .. " is here") end
    end
  end

  for id, name in pairs(present) do
    if not seen[id] then print(name .. " has left") end
  end
  present = seen
  sleep(0.5)
end
