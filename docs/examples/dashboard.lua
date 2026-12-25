-- A complete overlay: your health, a radar, nearby mobs and ores, and labels in the world.
-- Needs overlay glasses, a scanner, a sensor and an introspection module. A clock is optional.
--
-- This is a large program. If you are new to Plethora, begin with radar.lua and ore_xray.lua. They explain the same ideas
-- in smaller programs.
-- It has these parts:
--   1. Settings: colours, and which ores, mobs and blocks to show
--   2. Functions that draw a panel, a list and a label
--   3. The parts of the screen: your health and food, the time, the radar and the two lists
--   4. updateMobs, which looks for players and mobs, and updateBlocks, which looks for ores and other blocks
--   5. The end of the file, which repeats both of these all the time
local neuralInterface = peripheral.wrap("back") -- All modules together

-- Colours are 0xRRGGBBAA: red, green, blue and alpha. A lower alpha is more transparent.
local BACK, LINE, ACCENT = 0x08121ED0, 0x35D6F0A0, 0x35D6F0FF
local WHITE, GREY, DARK = 0xFFFFFFFF, 0x9FB4C4FF, 0xFFFFFF20
local HOSTILE, FRIENDLY, PLAYER = 0xFF4A4AFF, 0x5CE65CFF, 0xFFD24AFF
local SMALL = 2 / 3 -- The size of small text. Normal text has a size of 1.

-- The colour of each ore, and the item to show in the list. These colours have no alpha yet: 0xRRGGBB.
local ores = {
  diamond = { 0x35E6E6, "minecraft:diamond" }, emerald = { 0x40F080, "minecraft:emerald" },
  gold = { 0xFFD83B, "minecraft:raw_gold" }, iron = { 0xE8B795, "minecraft:raw_iron" },
  redstone = { 0xFF3030, "minecraft:redstone" }, lapis = { 0x4C78FF, "minecraft:lapis_lazuli" },
  copper = { 0xF07A48, "minecraft:raw_copper" }, coal = { 0x8A9096, "minecraft:coal" },
}
-- The types of mobs which are red. gmatch finds each word in the text, and the loop adds it to the table.
-- The result is the same as: hostile = { ["minecraft:zombie"] = true, ["minecraft:husk"] = true, ... }
local hostile = {}
for name in ("zombie husk drowned skeleton stray spider cave_spider creeper witch slime"):gmatch("%S+") do
  hostile["minecraft:" .. name] = true
end
-- Blocks which get a label, and the text on it
local devices = {
  ["plethora:manipulator_mark_1"] = "Manipulator Mk I", ["plethora:manipulator_mark_2"] = "Manipulator Mk II",
  ["plethora:redstone_integrator"] = "Redstone integrator", ["computercraft:turtle_advanced"] = "Turtle",
}

-- The 2D canvas is your screen, and the 3D canvas is the world. Both keep old drawings, so clear them first.
local canvas, canvas3d = neuralInterface.canvas(), neuralInterface.canvas3d()
canvas.clear()
canvas3d.clear()
local width = canvas.getSize() -- This also returns the height, but we do not need that

-- Draws a panel with two corners cut off.
-- Input: x, y: the position on the screen. panelWidth, panelHeight: the size. title: the text at the top, or nil for none.
-- Output: the group of the panel, to add other objects to. Also a function to change the height of the panel.
local function newPanel(x, y, panelWidth, panelHeight, title)
  -- The six corners of the panel for a height, as a list of { x, y }. Two of the four corners are cut off by 5.
  local function corners(height)
    return {
      { 5, 0 }, { panelWidth, 0 }, { panelWidth, height - 5 },
      { panelWidth - 5, height }, { 0, height }, { 0, 5 }
    }
  end
  local group, points = canvas.addGroup({ x, y }), corners(panelHeight)
  -- addPolygon wants each point as a separate value. table.unpack turns the list into separate values.
  local back = group.addPolygon(table.unpack(points))
  back.setColour(BACK)
  -- addLines draws the edge. After the six points, it wants the colour and the thickness.
  points[7], points[8] = LINE, 0.7
  local edge = group.addLines(table.unpack(points))
  if title then group.addText({ 8, 5 }, title, ACCENT, SMALL) end

  return group, function(height)
    -- Move each corner of the background and of the edge to its new position
    for i, point in ipairs(corners(height)) do
      back.setPoint(i, point[1], point[2])
      edge.setPoint(i, point[1], point[2])
    end
  end
end

-- Draws a panel with rows of text, which grows and shrinks when needed.
-- Input: x, y, panelWidth and title are the same as for newPanel. max: the most rows to show.
-- Output: a function to change the rows. Its input is a list of items. Each item is a table with a text, a colour, a text
-- for the right side, and sometimes an icon (the name of an item in Minecraft).
local function newList(x, y, panelWidth, title, max)
  local group, resize = newPanel(x, y, panelWidth, 18, title)
  local rows = {} -- The objects of each row: text, right, and an icon or a dot
  return function(items)
    local count = math.min(#items, max)
    for i = 1, count do
      local item, row, top = items[i], rows[i], 4 + i * 11
      -- Rows stay on the screen, and only their contents change. Add a new row if there are not enough.
      if not row then
        row = { text = group.addText({ 19, top }, ""), right = group.addText({ 0, 0 }, "", GREY) }
        if item.icon then row.icon = group.addItem({ 7, top - 1 }, item.icon, 0.55)
        else row.dot = group.addDot({ 11, top + 3.5 }, WHITE, 4) end
        rows[i] = row
      end
      if row.icon then row.icon.setItem(item.icon) else row.dot.setColour(item.colour) end
      row.text.setText(item.text)
      row.text.setColour(item.colour)
      row.right.setText(item.right)
      -- A letter is about 6 wide. Longer texts start further to the left, so that all of them end at the same place.
      row.right.setPosition(panelWidth - 6 - #item.right * 6, top)
    end
    -- Remove the rows that are left over from the last time, with all objects in them
    while #rows > count do
      for _, object in pairs(table.remove(rows)) do object.remove() end
    end
    -- An empty list only has space for the title
    resize(count == 0 and 18 or 19 + count * 11)
  end
end

-- Tells table.sort which of two items comes first: the one that is closer.
local function byDistance(first, second) return first.distance < second.distance end
-- Calculates how far away a position is, in a straight line.
local function length(x, y, z) return math.sqrt(x * x + y * y + z * z) end

-- Draws a text in the world, which always faces you.
-- Input: origin, the point in the world that the label belongs to. text. colour: the colour of the line at the left.
-- Output: the label, which starts at the origin. Use setPosition to move it.
local function newLabel(origin, text, colour)
  local label = origin.addFrame({ 0, 0, 0 }) -- A frame is a small 2D canvas in the world. 64 units are one block long.
  label.setDepthTested(false) -- Makes it visible through walls
  label.addRectangle(0, 0, #text * 6 + 8, 14, BACK)
  label.addRectangle(0, 0, 2, 14, colour)
  label.addText({ 5, 3 }, text, WHITE)
  return label
end

-- Your name, health and food
local vitals = newPanel(8, 8, 128, 46)
vitals.addText({ 8, 6 }, neuralInterface.getName(), WHITE)

-- Adds a bar with an icon to this panel.
-- Input: y: how far down it is. item: the name of the item to use as an icon. colour: the colour of the bar.
-- Output: a function that changes the bar. Give it the value to show, and the value at which the bar is full.
local function newBar(y, item, colour)
  vitals.addItem({ 7, y - 2 }, item, 0.6)
  vitals.addRectangle(20, y, 80, 5, DARK) -- The empty part
  -- The full part, with a light line on top of it to make it shine. They have no width yet.
  local bar, shine = vitals.addRectangle(20, y, 0, 5, colour), vitals.addRectangle(20, y, 0, 1.5, 0xFFFFFF60)
  -- Dark lines, which divide the bar in 10 parts
  for i = 1, 9 do vitals.addRectangle(20 + i * 8, y, 0.7, 5, 0x08121EFF) end
  local text = vitals.addText({ 105, y - 1.5 }, "", WHITE)
  return function(value, max)
    -- A full bar is 80 wide. math.min stops it from getting longer, such as when you have extra health.
    bar.setSize(80 * math.min(value / max, 1), 5)
    shine.setSize(80 * math.min(value / max, 1), 1.5)
    text.setText(tostring(math.ceil(value)))
  end
end

local health, food = newBar(20, "minecraft:golden_apple", 0xF04848FF), newBar(32, "minecraft:cooked_beef", 0xE09A3CFF)

-- The time, if there is a clock. Without a clock, updateTime does nothing.
local updateTime = function() end
if neuralInterface.getTime then
  local clock = newPanel(width / 2 - 38, 8, 76, 22)
  clock.addItem({ 6, 4 }, "minecraft:clock", 0.75)
  local text, day = clock.addText({ 23, 4 }, "", WHITE), clock.addText({ 23, 13 }, "", GREY, SMALL)
  updateTime = function()
    -- A day has 24000 ticks, and starts at 6:00. Add 6 hours, and use % to begin again at 0 after midnight.
    local time = (neuralInterface.getTime() + 6000) % 24000
    -- An hour is 1000 ticks, so a tick is 0.06 minutes. %02d is a whole number with at least two digits.
    text.setText(("%02d:%02d"):format(time / 1000, time % 1000 * 0.06))
    day.setText(("Day %d"):format(neuralInterface.getDay() + 1))
  end
end

-- The radar. RADIUS is its size on your screen, and RANGE is how many blocks fit in that.
local RADIUS, RANGE = 32, 16
-- The position of this group is the middle of the radar, so 0, 0 in the group is where you are
local radar = canvas.addGroup({ width - RADIUS - 10, RADIUS + 10 })

-- Calculates the points of a circle around 0, 0. The canvas has no circles, but a shape with 40 corners looks like one.
-- Input: radius, the size of the circle. Output: a list of points, each as { x, y }.
local function circle(radius)
  local points = {}
  for i = 1, 40 do points[i] = { math.cos(i * math.pi / 20) * radius, math.sin(i * math.pi / 20) * radius } end
  return points
end

-- The parts of the radar which never change
radar.addPolygon(table.unpack(circle(RADIUS))).setColour(BACK)
radar.addTriangle({ 0, 0 }, { -18, -26 }, { 18, -26 }, 0x35D6F028) -- What you are looking at
for i = 1, 3 do
  local ring = circle(RADIUS * i / 3)
  -- After the 40 points come the colour and the thickness. The outer ring is brighter and thicker.
  ring[41], ring[42] = i == 3 and ACCENT or 0x35D6F040, i == 3 and 1.5 or 0.7
  radar.addLines(table.unpack(ring))
end
radar.addLine({ -RADIUS, 0 }, { RADIUS, 0 }, 0x35D6F040, 0.7) -- From left to right
radar.addLine({ 0, -RADIUS }, { 0, RADIUS }, 0x35D6F040, 0.7) -- From top to bottom
radar.addDot({ 0, 0 }, WHITE, 3) -- You

-- The two lists. Call these functions with a list of items to show.
local showOres = newList(8, 62, 128, "ORES", 7)
local showMobs = newList(width - 136, 2 * RADIUS + 18, 128, "NEARBY", 6)

-- "dots" has the dot of each entity on the radar. The key is the ID of the entity.
local mobOrigin, dots = canvas3d.create(), {}

-- Looks for players and mobs once. Changes your health and food, the radar and the list of mobs.
local function updateMobs()
  local me, owner = neuralInterface.getID(), neuralInterface.getMetaOwner()
  mobOrigin.recenter()
  health(owner.health, owner.maxHealth)
  food(owner.food.hunger, 20)

  -- yaw: the direction you look in, in radians, as math.cos and math.sin need that
  -- seen: the IDs of all entities that are here now
  -- list: the items for the list on the screen
  local yaw, seen, list = math.rad(owner.yaw), {}, {}
  for _, entity in pairs(neuralInterface.sense()) do
    -- The sensor also finds you, items on the ground and lasers. Skip those.
    if entity.id ~= me and entity.key ~= "minecraft:item" and not entity.key:find("laser") then
      local x, y, z = entity.x, entity.y, entity.z
      -- Red for monsters, yellow for players and green for all others
      local colour = hostile[entity.key] and HOSTILE or entity.key == "minecraft:player" and PLAYER or FRIENDLY
      list[#list + 1] = { text = entity.displayName, colour = colour, distance = length(x, y, z) }
      list[#list].right = ("%dm"):format(list[#list].distance)

      -- Use the dot this entity already has, or add one if it is new
      seen[entity.id] = true
      if not dots[entity.id] then dots[entity.id] = radar.addDot({ 0, 0 }, colour, 3.5) end

      -- Turn the map, so that the direction you are looking in is at the top.
      -- x is how far to the east it is, and z is how far to the south. The formula turns that into how far it is
      -- to your right, and how far it is in front of you. Both are below 0 for the opposite direction.
      local right, forward = -x * math.cos(yaw) - z * math.sin(yaw), z * math.cos(yaw) - x * math.sin(yaw)
      -- The size of one block on the radar. Use a smaller scale for entities that are too far away, as they would be
      -- outside of the circle. They stay near the edge, in the right direction.
      local scale = RADIUS / math.max(RANGE, length(right, forward, 0) * 1.1)
      -- On the canvas, y goes down. So what is in front of you needs a minus sign to go up.
      dots[entity.id].setPosition(right * scale, -forward * scale)
    end
  end
  -- Remove the dots of entities which are gone
  for id, dot in pairs(dots) do
    if not seen[id] then dot.remove() dots[id] = nil end
  end
  table.sort(list, byDistance)
  showMobs(list)
end

-- "marks" is a list of everything that is drawn in the world. Each mark has the name of a block, and its objects:
-- two boxes for an ore, or a label for another block.
local blockOrigin, marks = canvas3d.create(), {}

-- Looks for ores and other blocks once. Changes the boxes and labels in the world, and the list of ores.
local function updateBlocks()
  -- Block positions are relative to the block your head is in, while the canvas is relative to your exact position
  local blocks, owner = neuralInterface.scan(), neuralInterface.getMetaOwner()
  -- head: where in that block your eyes are, from 0 to 1
  -- found: all blocks that need a box or a label
  -- list: the items for the list on the screen, with one for each kind of ore
  -- kinds: the same items as in "list", but with the name of the ore as the key. This makes them easy to find.
  local head, found, list, kinds = owner.withinBlock, {}, {}, {}

  -- Step 1: find the blocks that we want to show, and count the ores
  for _, block in pairs(blocks) do
    -- The part before "_ore" without the first words: "minecraft:deepslate_iron_ore" becomes "iron".
    -- This is nil for all blocks that are not an ore.
    local name = block.name:match("([^:_]+)_ore$")
    local ore, device = ores[name], devices[block.name]
    if ore or device then
      local distance = length(block.x, block.y, block.z)
      found[#found + 1] = { block = block, ore = ore, device = device }
      if ore then
        local kind = kinds[name]
        if not kind then
          -- The first one of this kind. "* 256 + 0xFF" adds an alpha of FF to the colour, which is completely solid.
          kind = { count = 0, distance = distance, icon = ore[2], colour = ore[1] * 256 + 0xFF }
          kinds[name], list[#list + 1] = kind, kind
        end
        kind.count, kind.distance = kind.count + 1, math.min(kind.distance, distance)
        -- gsub changes the first letter to a capital letter
        kind.text = ("%s x%d"):format(name:gsub("^%l", string.upper), kind.count)
        kind.right = ("%dm"):format(kind.distance)
      end
    end
  end

  -- Step 2: draw them in the world.
  -- Objects are used again, as moving them is faster than creating new ones.
  local x, y, z = head.x, head.y, head.z
  blockOrigin.recenter(-x, -y, -z) -- Move the origin to the corner of the block your head is in
  for i, item in ipairs(found) do
    local block, mark = item.block, marks[i]
    -- This mark is for another kind of block, so it has the wrong colour or text. Remove it, and make a new one.
    if mark and mark.name ~= block.name then
      for _, object in pairs(mark.objects) do object.remove() end
      mark = nil
    end
    if not mark then
      mark = { name = block.name, objects = {} }
      if item.ore then
        -- A small solid box inside a larger transparent one looks like it glows
        for j, size in ipairs { 0.96, 0.5 } do
          local box = blockOrigin.addBox(0, 0, 0, size, size, size, item.ore[1] * 256 + (j == 1 and 0x50 or 0xC0))
          box.setDepthTested(false)
          mark.objects[j] = box
        end
      else
        mark.objects[1] = newLabel(blockOrigin, item.device, ACCENT)
      end
      marks[i] = mark
    end
    -- The position of a box is its corner, so move it a bit to put it in the middle of the block.
    -- A label goes above the block.
    if item.ore then
      mark.objects[1].setPosition(block.x + 0.02, block.y + 0.02, block.z + 0.02)
      mark.objects[2].setPosition(block.x + 0.25, block.y + 0.25, block.z + 0.25)
    else
      mark.objects[1].setPosition(block.x + 0.5, block.y + 1.3, block.z + 0.5)
    end
  end
  -- Remove the marks that are left over from the last time
  for i = #marks, #found + 1, -1 do
    for _, object in pairs(table.remove(marks).objects) do object.remove() end
  end

  -- Step 3: show the list, with the closest ore first
  table.sort(list, byDistance)
  showOres(list)
end

-- parallel runs both functions at the same time. While one of them waits, the other one continues.
-- Every method of a module takes at least one tick (1/20 of a second), so this updates everything more often.
parallel.waitForAny(
  function() while true do updateMobs() updateTime() sleep(0.1) end end,
  function() while true do updateBlocks() sleep(0.1) end end
)
