-- Opens a door for certain players only.
-- Needs a manipulator with an entity sensor, and a redstone integrator next to an iron door.
local allowed = { ["Steve"] = true, ["Alex"] = true }
local DOOR = "north" -- The side of the integrator the door is on
local RANGE = 4

local manipulator = peripheral.find("manipulator") or error("No manipulator found", 0)
local integrator = peripheral.find("redstone_integrator") or error("No redstone integrator found", 0)

local function isWelcome(entity)
  return entity.key == "minecraft:player" and allowed[entity.name]
    and math.abs(entity.x) <= RANGE and math.abs(entity.y) <= RANGE and math.abs(entity.z) <= RANGE
end

while true do
  local open = false
  for _, entity in ipairs(manipulator.sense()) do
    if isWelcome(entity) then open = true end
  end
  integrator.setOutput(DOOR, open)
  sleep(0.25)
end
