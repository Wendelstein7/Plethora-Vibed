-- Opens a door for certain players only.
-- Needs a manipulator with an entity sensor, and a redstone integrator next to an iron door.

-- The names of the players who can use the door. Change these to your own.
local allowed = { ["Steve"] = true, ["Alex"] = true }
local DOOR = "north" -- The side of the integrator the door is on
local RANGE = 4 -- How close a player must be, in blocks

local manipulator = peripheral.find("manipulator") or error("No manipulator found", 0)
local integrator = peripheral.find("redstone_integrator") or error("No redstone integrator found", 0)

-- Checks whether the door must open for an entity.
-- Input: entity, one of the entities from sense(). Output: true (or something else that is not false or nil) if so.
local function isWelcome(entity)
  -- The key is the type of the entity. Check it, as anybody can give a pig the name of a player.
  -- x, y and z tell how far away it is, and are below 0 to the west, down and north. math.abs removes the minus sign.
  return entity.key == "minecraft:player" and allowed[entity.name]
    and math.abs(entity.x) <= RANGE and math.abs(entity.y) <= RANGE and math.abs(entity.z) <= RANGE
end

while true do
  -- The door stays closed, unless there is at least one player who is welcome
  local open = false
  for _, entity in ipairs(manipulator.sense()) do
    if isWelcome(entity) then open = true end
  end
  integrator.setOutput(DOOR, open) -- A redstone signal opens the door. Without a signal, it closes.
  sleep(0.25)
end
