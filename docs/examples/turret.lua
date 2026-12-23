-- Shoots nearby monsters with a laser.
-- Needs a manipulator with an entity sensor and a frickin' laser beam.
local manipulator = peripheral.find("manipulator") or error("No manipulator found", 0)

local RANGE = 12
local hostile = {
  ["minecraft:zombie"] = true, ["minecraft:husk"] = true, ["minecraft:drowned"] = true,
  ["minecraft:skeleton"] = true, ["minecraft:stray"] = true, ["minecraft:spider"] = true,
  ["minecraft:creeper"] = true, ["minecraft:witch"] = true,
}

local function distance(entity)
  return math.sqrt(entity.x ^ 2 + entity.y ^ 2 + entity.z ^ 2)
end

local function findTarget()
  local closest
  for _, entity in ipairs(manipulator.sense()) do
    if hostile[entity.key] and distance(entity) <= RANGE then
      if not closest or distance(entity) < distance(closest) then closest = entity end
    end
  end
  return closest
end

while true do
  local target = findTarget()
  if target then
    -- Aim at its body rather than its eyes, as that is easier to hit
    local x, y, z = target.x, target.y - 0.5, target.z
    local yaw = math.deg(math.atan2(-x, z))
    local pitch = math.deg(-math.atan2(y, math.sqrt(x * x + z * z)))
    manipulator.fire(yaw, pitch, 2)
  end
  sleep(0.5) -- Mobs can not be hurt again right away
end
