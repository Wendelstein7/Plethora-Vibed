-- Shows ores through walls, and lists what is nearby.
-- Needs overlay glasses, a scanner, a sensor and an introspection module.
local ni = peripheral.wrap("back")

-- The colour of each ore, and the item to show in the list
local ores = {
  coal = { 0x8A9096, "coal" }, copper = { 0xE07040, "raw_copper" }, iron = { 0xD8AF93, "raw_iron" },
  gold = { 0xFCEE4B, "raw_gold" }, redstone = { 0xFF2020, "redstone" }, lapis = { 0x4060FF, "lapis_lazuli" },
  diamond = { 0x20E0E0, "diamond" }, emerald = { 0x40F080, "emerald" }, quartz = { 0xEAE5DE, "quartz" },
}

local canvas, canvas3d = ni.canvas(), ni.canvas3d()
canvas.clear()
canvas3d.clear()
local origin = canvas3d.create()

-- Boxes are kept in a pool, as moving a box is faster than creating a new one
local boxes, used = {}, 0
local function drawBox(x, y, z, size, colour)
  used = used + 1
  local box = boxes[used]
  if not box then
    box = origin.addBox(0, 0, 0)
    box.setDepthTested(false)
    boxes[used] = box
  end
  box.setSize(size, size, size)
  box.setPosition(x + (1 - size) / 2, y + (1 - size) / 2, z + (1 - size) / 2)
  box.setColour(colour)
end

local list = canvas.addGroup({ 8, 60 })
list.addRectangle(0, 0, 104, 15, 0x08121EE0)
list.addRectangle(0, 0, 104, 1, 0x35D6F0FF)
list.addText({ 6, 4 }, "Ores nearby", 0x35D6F0FF)
local lines = {}

local function update()
  -- Block positions are relative to the block our head is in, while the canvas is relative to our exact position.
  local blocks, head = ni.scan(), ni.getMetaOwner().withinBlock
  origin.recenter(-head.x, -head.y, -head.z)

  used = 0
  local counts, names = {}, {}
  for _, block in pairs(blocks) do
    local name = block.name:match(":deepslate_(.+)_ore$") or block.name:match(":nether_(.+)_ore$") or block.name:match(":(.+)_ore$")
    if name and ores[name] then
      -- A small box inside a larger one looks like it glows
      drawBox(block.x, block.y, block.z, 0.95, ores[name][1] * 256 + 0x50)
      drawBox(block.x, block.y, block.z, 0.55, ores[name][1] * 256 + 0xB0)
      if not counts[name] then names[#names + 1] = name end
      counts[name] = (counts[name] or 0) + 1
    end
  end
  for i = #boxes, used + 1, -1 do table.remove(boxes).remove() end

  table.sort(names, function(a, b) return counts[a] > counts[b] or counts[a] == counts[b] and a < b end)
  for i, name in ipairs(names) do
    local line = lines[i]
    if not line then
      local y = 3 + i * 12
      line = {
        back = list.addRectangle(0, y, 104, 12, 0x08121EB0), icon = list.addItem({ 5, y + 1 }, "minecraft:coal", 0.6),
        text = list.addText({ 18, y + 2 }, ""), count = list.addText({ 0, 0 }, "", 0xFFFFFFFF),
      }
      lines[i] = line
    end
    local count = tostring(counts[name])
    line.icon.setItem("minecraft:" .. ores[name][2])
    line.text.setText(name)
    line.text.setColour(ores[name][1] * 256 + 0xFF)
    line.count.setText(count)
    line.count.setPosition(99 - #count * 6, 5 + i * 12)
  end
  while #lines > #names do
    for _, object in pairs(table.remove(lines)) do object.remove() end
  end
end

while true do
  update()
  sleep(0.1)
end
