-- A complete overlay: your health, a radar, nearby mobs and ores, and labels in the world.
-- Needs overlay glasses, a scanner, a sensor and an introspection module. A clock is optional.
local ni = peripheral.wrap("back")

local BACK, LINE, ACCENT = 0x08121ED0, 0x35D6F0A0, 0x35D6F0FF
local WHITE, GREY, DARK = 0xFFFFFFFF, 0x9FB4C4FF, 0xFFFFFF20
local HOSTILE, FRIENDLY, PLAYER = 0xFF4A4AFF, 0x5CE65CFF, 0xFFD24AFF
local SMALL = 2 / 3

local ores = {
  diamond = { 0x35E6E6, "minecraft:diamond" }, emerald = { 0x40F080, "minecraft:emerald" },
  gold = { 0xFFD83B, "minecraft:raw_gold" }, iron = { 0xE8B795, "minecraft:raw_iron" },
  redstone = { 0xFF3030, "minecraft:redstone" }, lapis = { 0x4C78FF, "minecraft:lapis_lazuli" },
  copper = { 0xF07A48, "minecraft:raw_copper" }, coal = { 0x8A9096, "minecraft:coal" },
}
local hostile = {}
for name in ("zombie husk drowned skeleton stray spider cave_spider creeper witch slime"):gmatch("%S+") do
  hostile["minecraft:" .. name] = true
end
-- Blocks which get a label
local devices = {
  ["plethora:manipulator_mark_1"] = "Manipulator Mk I", ["plethora:manipulator_mark_2"] = "Manipulator Mk II",
  ["plethora:redstone_integrator"] = "Redstone integrator", ["computercraft:turtle_advanced"] = "Turtle",
}

local canvas, canvas3d = ni.canvas(), ni.canvas3d()
canvas.clear()
canvas3d.clear()
local width = canvas.getSize()

-- A panel with two corners cut off. This also returns a function to change its height.
local function newPanel(x, y, w, h, title)
  local function corners(height)
    return { { 5, 0 }, { w, 0 }, { w, height - 5 }, { w - 5, height }, { 0, height }, { 0, 5 } }
  end
  local group, points = canvas.addGroup({ x, y }), corners(h)
  local back = group.addPolygon(table.unpack(points))
  back.setColour(BACK)
  points[7], points[8] = LINE, 0.7
  local edge = group.addLines(table.unpack(points))
  if title then group.addText({ 8, 5 }, title, ACCENT, SMALL) end

  return group, function(height)
    for i, point in ipairs(corners(height)) do
      back.setPoint(i, point[1], point[2])
      edge.setPoint(i, point[1], point[2])
    end
  end
end

-- A panel with rows of text, which grows and shrinks when needed
local function newList(x, y, w, title, max)
  local group, resize = newPanel(x, y, w, 18, title)
  local rows = {}
  return function(items)
    local count = math.min(#items, max)
    for i = 1, count do
      local item, row, top = items[i], rows[i], 4 + i * 11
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
      row.right.setPosition(w - 6 - #item.right * 6, top)
    end
    while #rows > count do
      for _, object in pairs(table.remove(rows)) do object.remove() end
    end
    resize(count == 0 and 18 or 19 + count * 11)
  end
end

local function byDistance(a, b) return a.distance < b.distance end
local function length(x, y, z) return math.sqrt(x * x + y * y + z * z) end

-- Text in the world, which always faces you
local function newLabel(origin, text, colour)
  local label = origin.addFrame({ 0, 0, 0 })
  label.setDepthTested(false)
  label.addRectangle(0, 0, #text * 6 + 8, 14, BACK)
  label.addRectangle(0, 0, 2, 14, colour)
  label.addText({ 5, 3 }, text, WHITE)
  return label
end

-- Your name, health and food
local vitals = newPanel(8, 8, 128, 46)
vitals.addText({ 8, 6 }, ni.getName(), WHITE)
local function newBar(y, item, colour)
  vitals.addItem({ 7, y - 2 }, item, 0.6)
  vitals.addRectangle(20, y, 80, 5, DARK)
  local bar, shine = vitals.addRectangle(20, y, 0, 5, colour), vitals.addRectangle(20, y, 0, 1.5, 0xFFFFFF60)
  for i = 1, 9 do vitals.addRectangle(20 + i * 8, y, 0.7, 5, 0x08121EFF) end
  local text = vitals.addText({ 105, y - 1.5 }, "", WHITE)
  return function(value, max)
    bar.setSize(80 * math.min(value / max, 1), 5)
    shine.setSize(80 * math.min(value / max, 1), 1.5)
    text.setText(tostring(math.ceil(value)))
  end
end
local health, food = newBar(20, "minecraft:golden_apple", 0xF04848FF), newBar(32, "minecraft:cooked_beef", 0xE09A3CFF)

-- The time, if there is a clock
local updateTime = function() end
if ni.getTime then
  local clock = newPanel(width / 2 - 38, 8, 76, 22)
  clock.addItem({ 6, 4 }, "minecraft:clock", 0.75)
  local text, day = clock.addText({ 23, 4 }, "", WHITE), clock.addText({ 23, 13 }, "", GREY, SMALL)
  updateTime = function()
    local time = (ni.getTime() + 6000) % 24000
    text.setText(("%02d:%02d"):format(time / 1000, time % 1000 * 0.06))
    day.setText(("Day %d"):format(ni.getDay() + 1))
  end
end

-- The radar
local RADIUS, RANGE = 32, 16
local radar = canvas.addGroup({ width - RADIUS - 10, RADIUS + 10 })
local function circle(radius)
  local points = {}
  for i = 1, 40 do points[i] = { math.cos(i * math.pi / 20) * radius, math.sin(i * math.pi / 20) * radius } end
  return points
end
radar.addPolygon(table.unpack(circle(RADIUS))).setColour(BACK)
radar.addTriangle({ 0, 0 }, { -18, -26 }, { 18, -26 }, 0x35D6F028) -- What you are looking at
for i = 1, 3 do
  local ring = circle(RADIUS * i / 3)
  ring[41], ring[42] = i == 3 and ACCENT or 0x35D6F040, i == 3 and 1.5 or 0.7
  radar.addLines(table.unpack(ring))
end
radar.addLine({ -RADIUS, 0 }, { RADIUS, 0 }, 0x35D6F040, 0.7)
radar.addLine({ 0, -RADIUS }, { 0, RADIUS }, 0x35D6F040, 0.7)
radar.addDot({ 0, 0 }, WHITE, 3)

local showOres = newList(8, 62, 128, "ORES", 7)
local showMobs = newList(width - 136, 2 * RADIUS + 18, 128, "NEARBY", 6)

local mobOrigin, dots = canvas3d.create(), {}
local function updateMobs()
  local me, owner = ni.getID(), ni.getMetaOwner()
  mobOrigin.recenter()
  health(owner.health, owner.maxHealth)
  food(owner.food.hunger, 20)

  local yaw, seen, list = math.rad(owner.yaw), {}, {}
  for _, entity in pairs(ni.sense()) do
    if entity.id ~= me and entity.key ~= "minecraft:item" and not entity.key:find("laser") then
      local x, y, z = entity.x, entity.y, entity.z
      local colour = hostile[entity.key] and HOSTILE or entity.key == "minecraft:player" and PLAYER or FRIENDLY
      list[#list + 1] = { text = entity.displayName, colour = colour, distance = length(x, y, z) }
      list[#list].right = ("%dm"):format(list[#list].distance)

      seen[entity.id] = true
      if not dots[entity.id] then dots[entity.id] = radar.addDot({ 0, 0 }, colour, 3.5) end
      -- Turn the map, so that the direction you are looking in is at the top
      local right, forward = -x * math.cos(yaw) - z * math.sin(yaw), z * math.cos(yaw) - x * math.sin(yaw)
      local scale = RADIUS / math.max(RANGE, length(right, forward, 0) * 1.1)
      dots[entity.id].setPosition(right * scale, -forward * scale)
    end
  end
  for id, dot in pairs(dots) do
    if not seen[id] then dot.remove() dots[id] = nil end
  end
  table.sort(list, byDistance)
  showMobs(list)
end

local blockOrigin, marks = canvas3d.create(), {}
local function updateBlocks()
  -- Block positions are relative to the block your head is in, while the canvas is relative to your exact position
  local blocks, owner = ni.scan(), ni.getMetaOwner()
  local head, found, list, kinds = owner.withinBlock, {}, {}, {}
  for _, block in pairs(blocks) do
    local name = block.name:match("([^:_]+)_ore$")
    local ore, device = ores[name], devices[block.name]
    if ore or device then
      local distance = length(block.x, block.y, block.z)
      found[#found + 1] = { block = block, ore = ore, device = device }
      if ore then
        local kind = kinds[name]
        if not kind then
          kind = { count = 0, distance = distance, icon = ore[2], colour = ore[1] * 256 + 0xFF }
          kinds[name], list[#list + 1] = kind, kind
        end
        kind.count, kind.distance = kind.count + 1, math.min(kind.distance, distance)
        kind.text = ("%s x%d"):format(name:gsub("^%l", string.upper), kind.count)
        kind.right = ("%dm"):format(kind.distance)
      end
    end
  end

  -- Objects are used again, as moving them is faster than creating new ones
  local x, y, z = head.x, head.y, head.z
  blockOrigin.recenter(-x, -y, -z)
  for i, item in ipairs(found) do
    local block, mark = item.block, marks[i]
    if mark and mark.name ~= block.name then
      for _, object in pairs(mark.objects) do object.remove() end
      mark = nil
    end
    if not mark then
      mark = { name = block.name, objects = {} }
      if item.ore then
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
    if item.ore then
      mark.objects[1].setPosition(block.x + 0.02, block.y + 0.02, block.z + 0.02)
      mark.objects[2].setPosition(block.x + 0.25, block.y + 0.25, block.z + 0.25)
    else
      mark.objects[1].setPosition(block.x + 0.5, block.y + 1.3, block.z + 0.5)
    end
  end
  for i = #marks, #found + 1, -1 do
    for _, object in pairs(table.remove(marks).objects) do object.remove() end
  end
  table.sort(list, byDistance)
  showOres(list)
end

parallel.waitForAny(
  function() while true do updateMobs() updateTime() sleep(0.1) end end,
  function() while true do updateBlocks() sleep(0.1) end end
)
