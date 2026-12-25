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
local function circle(radius)
  local points = {}
  for i = 1, 32 do
    local angle = i / 32 * 2 * math.pi
    points[i] = { math.cos(angle) * radius, math.sin(angle) * radius }
  end
  return points
end
radar.addPolygon(table.unpack(circle(RADIUS))).setColour(0x003000C0)
radar.addTriangle({ 0, 0 }, { -18, -26 }, { 18, -26 }, 0x00FF0030) -- What you are looking at
for i = 1, 3 do
  local ring = circle(RADIUS * i / 3)
  ring[33], ring[34] = i == 3 and 0x00FF00FF or 0x00FF0050, i == 3 and 2 or 0.7
  radar.addLines(table.unpack(ring))
end
radar.addLine({ -RADIUS, 0 }, { RADIUS, 0 }, 0x00FF0050, 0.7)
radar.addLine({ 0, -RADIUS }, { 0, RADIUS }, 0x00FF0050, 0.7)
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
        marker.back = marker.frame.addRectangle(-4, -4, 0, 24, 0x000000A0)
        marker.text = marker.frame.addText({ 4, 2 }, "", colour, 2)
        markers[entity.id] = marker
      end

      -- Turn the map, so that the direction we're looking in is at the top
      local x, z = entity.x, entity.z
      local right, forward = -x * math.cos(yaw) - z * math.sin(yaw), z * math.cos(yaw) - x * math.sin(yaw)
      local scale = RADIUS / RANGE
      marker.dot.setPosition(right * scale, -forward * scale)

      local distance = math.sqrt(entity.x ^ 2 + entity.y ^ 2 + entity.z ^ 2)
      local text = ("%s %.1fm"):format(entity.displayName, distance)
      marker.text.setText(text)
      marker.back.setSize(#text * 12 + 10, 24)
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
