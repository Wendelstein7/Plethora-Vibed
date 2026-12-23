-- Shoots hostile mobs with a laser, and leaves all others alone.
local manipulator = peripheral.find("manipulator")
local hostile = { ["minecraft:husk"] = true }
local shots, kills = 0, 0

local function findTarget()
  for _, entity in pairs(manipulator.sense()) do
    if hostile[entity.key] and math.abs(entity.x) < 5 and math.abs(entity.z) < 6 then return entity end
  end
end

local target = findTarget()
assert(target, "No target")
while target do
  local id = target.id
  while true do
    local entity = manipulator.getMetaByID(id)
    if not entity or not entity.isAlive then break end

    -- Aim at the entity's body, rather than its eyes
    local x, y, z = entity.x, entity.y - 0.6, entity.z
    local yaw = math.deg(math.atan2(-x, z))
    local pitch = math.deg(-math.atan2(y, math.sqrt(x * x + z * z)))
    manipulator.fire(yaw, pitch, 2)
    shots = shots + 1
    if shots > 40 then error("Still alive after " .. shots .. " shots, with health " .. entity.health) end
    sleep(0.6) -- Mobs are invulnerable for a short while after being hit
  end
  kills = kills + 1
  target = findTarget()
end

expect(kills, 2, "kills")
expect(shots >= 6, true, "shots (" .. shots .. ")")
