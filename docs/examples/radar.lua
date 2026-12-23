-- A radar with all nearby mobs, which also marks them in the world.
-- Needs overlay glasses, a sensor and an introspection module.
local ni = peripheral.wrap("back")
local hostile = { ["minecraft:zombie"] = true, ["minecraft:husk"] = true, ["minecraft:skeleton"] = true, ["minecraft:creeper"] = true, ["minecraft:spider"] = true }

local RADIUS, RANGE = 32, 16
local canvas, canvas3d = ni.canvas(), ni.canvas3d()
canvas.clear()
canvas3d.clear()
local origin = canvas3d.create()

local radar = canvas.addGroup({ 512 - RADIUS - 8, RADIUS + 8 })
local circle = {}
for i = 1, 32 do
  local angle = i / 32 * 2 * math.pi
  circle[i] = { math.cos(angle) * RADIUS, math.sin(angle) * RADIUS }
end
radar.addPolygon(table.unpack(circle)).setColour(0x003000C0)
circle[33], circle[34] = 0x00FF00FF, 2
radar.addLines(table.unpack(circle))
radar.addDot({ 0, 0 }, 0xFFFFFFFF, 3)

local markers = {}
local function update()
  local yaw = math.rad(ni.getMetaOwner().yaw)
  origin.recenter()

  local me, seen = ni.getID(), {}
  for _, entity in pairs(ni.sense()) do
    if entity.id ~= me and entity.key ~= "minecraft:item" then
      seen[entity.id] = true
      local colour = hostile[entity.key] and 0xFF0000FF or 0x00FF00FF
      local marker = markers[entity.id]
      if not marker then
        marker = { dot = radar.addDot({ 0, 0 }, colour, 4), frame = origin.addFrame({ 0, 0, 0 }) }
        marker.frame.setDepthTested(false)
        marker.text = marker.frame.addText({ 0, 0 }, "", colour, 2)
        markers[entity.id] = marker
      end

      -- Turn the map, so that the direction we're looking in is at the top
      local x, z = entity.x, entity.z
      local right, forward = -x * math.cos(yaw) - z * math.sin(yaw), z * math.cos(yaw) - x * math.sin(yaw)
      local scale = RADIUS / RANGE
      marker.dot.setPosition(right * scale, -forward * scale)

      local distance = math.sqrt(entity.x ^ 2 + entity.y ^ 2 + entity.z ^ 2)
      marker.text.setText(("%s %.1fm"):format(entity.displayName, distance))
      marker.frame.setPosition(entity.x, entity.y + 1, entity.z)
    end
  end

  for id, marker in pairs(markers) do
    if not seen[id] then
      marker.dot.remove()
      marker.frame.remove()
      markers[id] = nil
    end
  end
end

while true do
  update()
  sleep(0.1)
end
