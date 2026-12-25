-- A radar with all nearby mobs, which also marks them in the world.
-- Needs overlay glasses, a sensor and an introspection module.
--
-- How it works: the program draws the empty radar once. Then, ten times per second, it asks the sensor who is nearby.
-- Each entity has a marker, which is a dot on the radar and a label in the world. The program moves these each time.
local neuralInterface = peripheral.wrap("back")
-- The types of mobs which are red on the radar. All others are green.
local hostile = {
  ["minecraft:zombie"] = true, ["minecraft:husk"] = true, ["minecraft:skeleton"] = true,
  ["minecraft:creeper"] = true, ["minecraft:spider"] = true
}

-- RADIUS is the size of the radar on your screen, and RANGE is how many blocks fit in that
local RADIUS, RANGE = 32, 16
local canvas, canvas3d = neuralInterface.canvas(), neuralInterface.canvas3d()
canvas.clear()
canvas3d.clear()
-- An origin is a point in the world. The position of each label is relative to it.
local origin = canvas3d.create()

-- The position of this group is the middle of the radar, so 0, 0 in the group is where you are.
-- The canvas is 512 wide, which puts the radar at the top right.
local radar = canvas.addGroup({ 512 - RADIUS - 8, RADIUS + 8 })

-- Calculates the points of a circle around 0, 0. The canvas has no circles, but a shape with 32 corners looks like one.
-- Input: radius, the size of the circle. Output: a list of points, each as { x, y }.
local function circle(radius)
  local points = {}
  for i = 1, 32 do
    local angle = i / 32 * 2 * math.pi -- 2 * pi is all the way around
    points[i] = { math.cos(angle) * radius, math.sin(angle) * radius }
  end
  return points
end

-- The parts of the radar which never change.
-- addPolygon wants each point as a separate value. table.unpack turns the list into separate values.
radar.addPolygon(table.unpack(circle(RADIUS))).setColour(0x003000C0) -- The background
radar.addTriangle({ 0, 0 }, { -18, -26 }, { 18, -26 }, 0x00FF0030) -- What you are looking at
for i = 1, 3 do
  local ring = circle(RADIUS * i / 3)
  -- After the 32 points, addLines wants the colour and the thickness. The outer ring is brighter and thicker.
  ring[33], ring[34] = i == 3 and 0x00FF00FF or 0x00FF0050, i == 3 and 2 or 0.7
  radar.addLines(table.unpack(ring))
end
radar.addLine({ -RADIUS, 0 }, { RADIUS, 0 }, 0x00FF0050, 0.7) -- From left to right
radar.addLine({ 0, -RADIUS }, { 0, RADIUS }, 0x00FF0050, 0.7) -- From top to bottom
radar.addDot({ 0, 0 }, 0xFFFFFFFF, 3) -- You

-- The marker of each entity. The key is the ID of the entity, and the value is a table with its objects.
local markers = {}

-- Looks around once. Moves the markers, adds new ones, and removes those of entities which are gone.
local function update()
  -- The direction you look in. math.rad turns it into radians, as math.cos and math.sin need that.
  local yaw = math.rad(neuralInterface.getMetaOwner().yaw)
  origin.recenter() -- Move the origin to your eyes, because the positions of entities are relative to them

  local me, seen = neuralInterface.getID(), {} -- "seen" has the IDs of all entities that are here now
  for _, entity in pairs(neuralInterface.sense()) do
    -- The sensor also finds you, and items on the ground. Skip those.
    if entity.id ~= me and entity.key ~= "minecraft:item" then
      seen[entity.id] = true
      local colour = hostile[entity.key] and 0xFF0000FF or 0x00FF00FF

      -- If this entity is new, create its objects. If not, use the ones it already has.
      local marker = markers[entity.id]
      if not marker then
        -- A frame is a small 2D canvas in the world, which always faces you. 64 units are as long as one block.
        marker = { dot = radar.addDot({ 0, 0 }, colour, 4), frame = origin.addFrame({ 0, 0, 0 }) }
        marker.frame.setDepthTested(false) -- Makes the label visible through walls
        marker.back = marker.frame.addRectangle(-4, -4, 0, 24, 0x000000A0)
        marker.text = marker.frame.addText({ 4, 2 }, "", colour, 2)
        markers[entity.id] = marker
      end

      -- Turn the map, so that the direction we're looking in is at the top.
      -- x is how far to the east it is, and z is how far to the south. The formula turns that into how far it is
      -- to your right, and how far it is in front of you. Both are below 0 for the opposite direction.
      local x, z = entity.x, entity.z
      local right, forward = -x * math.cos(yaw) - z * math.sin(yaw), z * math.cos(yaw) - x * math.sin(yaw)
      local scale = RADIUS / RANGE -- How large one block is on the radar
      -- On the canvas, y goes down. So what is in front of you needs a minus sign to go up.
      marker.dot.setPosition(right * scale, -forward * scale)

      -- %s is replaced by the name, and %.1f by the distance with one digit after the point
      local distance = math.sqrt(entity.x ^ 2 + entity.y ^ 2 + entity.z ^ 2)
      local text = ("%s %.1fm"):format(entity.displayName, distance)
      marker.text.setText(text)
      marker.back.setSize(#text * 12 + 10, 24) -- A letter is about 12 wide at this size
      marker.frame.setPosition(entity.x, entity.y + 1, entity.z) -- One block above its eyes
    end
  end

  -- Remove the markers of entities which we do not see any more
  for id, marker in pairs(markers) do
    if not seen[id] then
      marker.dot.remove()
      marker.frame.remove() -- This also removes the background and the text in the frame
      markers[id] = nil
    end
  end
end

while true do
  update()
  sleep(0.1)
end
