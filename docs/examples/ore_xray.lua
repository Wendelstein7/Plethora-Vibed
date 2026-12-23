-- Shows ores through walls, and lists what is nearby.
-- Needs overlay glasses, a scanner, a sensor and an introspection module.
local ni = peripheral.wrap("back")

local ores = {
  coal = 0x505050, copper = 0xE07040, iron = 0xD8AF93, gold = 0xFCEE4B, redstone = 0xFF2020,
  lapis = 0x4060FF, diamond = 0x20E0E0, emerald = 0x40F080, quartz = 0xEAE5DE,
}

local canvas, canvas3d = ni.canvas(), ni.canvas3d()
canvas.clear()
canvas3d.clear()
local origin = canvas3d.create()

-- Boxes are kept in a pool, as moving a box is faster than creating a new one
local boxes, used = {}, 0
local function drawBox(x, y, z, colour)
  used = used + 1
  local box = boxes[used]
  if not box then
    box = origin.addBox(0, 0, 0, 0.8, 0.8, 0.8)
    box.setDepthTested(false)
    boxes[used] = box
  end
  box.setPosition(x + 0.1, y + 0.1, z + 0.1)
  box.setColour(colour * 256 + 0x90)
end

local list = canvas.addGroup({ 6, 60 })
list.addRectangle(-3, -3, 90, 14, 0x000000A0)
list.addText({ 0, 0 }, "Ores nearby", 0xFFFFFFFF)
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
      drawBox(block.x, block.y, block.z, ores[name])
      if not counts[name] then names[#names + 1] = name end
      counts[name] = (counts[name] or 0) + 1
    end
  end
  for i = #boxes, used + 1, -1 do table.remove(boxes).remove() end

  table.sort(names, function(a, b) return counts[a] > counts[b] or counts[a] == counts[b] and a < b end)
  for i, name in ipairs(names) do
    local line = lines[i]
    if not line then
      line = { back = list.addRectangle(-3, i * 12 - 1, 90, 12, 0x00000080), text = list.addText({ 0, i * 12 + 1 }, "") }
      lines[i] = line
    end
    line.text.setText(("%dx %s"):format(counts[name], name))
    line.text.setColour(ores[name] * 256 + 0xFF)
  end
  while #lines > #names do
    local line = table.remove(lines)
    line.back.remove()
    line.text.remove()
  end
end

while true do
  update()
  sleep(0.1)
end
