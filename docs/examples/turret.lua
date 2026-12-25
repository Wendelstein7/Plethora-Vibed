-- Shoots nearby monsters with a laser.
-- Needs a manipulator with an entity sensor and a frickin' laser beam.

-- A manipulator has the methods of all its modules: sense is from the sensor, and fire is from the laser
local manipulator = peripheral.find("manipulator") or error("No manipulator found", 0)

local RANGE = 12 -- In blocks
-- The types of mobs to shoot at. All others are safe, and so are players.
local hostile = {
  ["minecraft:zombie"] = true, ["minecraft:husk"] = true, ["minecraft:drowned"] = true,
  ["minecraft:skeleton"] = true, ["minecraft:stray"] = true, ["minecraft:spider"] = true,
  ["minecraft:creeper"] = true, ["minecraft:witch"] = true,
}

-- Calculates how far away an entity is, in a straight line.
-- Input: entity, one of the entities from sense(). Output: the distance in blocks.
local function distance(entity)
  return math.sqrt(entity.x ^ 2 + entity.y ^ 2 + entity.z ^ 2)
end

-- Finds the closest monster.
-- Output: the entity, or nil if there are no monsters within range.
local function findTarget()
  local closest
  for _, entity in ipairs(manipulator.sense()) do
    if hostile[entity.key] and distance(entity) <= RANGE then
      -- Keep this one if it is the first, or if it is closer than the one we have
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

    -- The laser needs a direction, but we have a position. Turn that into two angles, in degrees.
    -- Yaw is the direction around the turret: 0 is south, and 90 is west.
    local yaw = math.deg(math.atan2(-x, z))
    -- Pitch is how far up or down: -90 is up, and 90 is down. math.sqrt gives the distance over the ground.
    local pitch = math.deg(-math.atan2(y, math.sqrt(x * x + z * z)))

    manipulator.fire(yaw, pitch, 2) -- A potency of 2 does 8 damage, which is four hearts
  end
  sleep(0.5) -- Mobs cannot be hurt again right away
end
