-- Shows ores through walls, and lists what is nearby.
-- Needs overlay glasses, a scanner, a sensor and an introspection module.
--
-- How it works: ten times per second, the program scans all blocks around you. It draws boxes in the world (on the 3D
-- canvas) where the ores are, and a list on your screen (on the 2D canvas) with how many there are.
local neuralInterface = peripheral.wrap("back")

-- The colour of each ore, and the item to show in the list.
-- These colours are 0xRRGGBB. The program adds the alpha (how solid it looks) later, as each object needs another one.
local ores = {
  coal = { 0x8A9096, "coal" }, copper = { 0xE07040, "raw_copper" }, iron = { 0xD8AF93, "raw_iron" },
  gold = { 0xFCEE4B, "raw_gold" }, redstone = { 0xFF2020, "redstone" }, lapis = { 0x4060FF, "lapis_lazuli" },
  diamond = { 0x20E0E0, "diamond" }, emerald = { 0x40F080, "emerald" }, quartz = { 0xEAE5DE, "quartz" },
}

-- Both canvases keep old drawings, so clear them first
local canvas, canvas3d = neuralInterface.canvas(), neuralInterface.canvas3d()
canvas.clear()
canvas3d.clear()
-- An origin is a point in the world. The position of each box is relative to it.
local origin = canvas3d.create()

-- Boxes are kept in a pool, as moving a box is faster than creating a new one.
-- "boxes" has all boxes that exist, and "used" is how many of them we need this time.
local boxes, used = {}, 0

-- Draws a box in the middle of a block. Uses the next box of the pool, or adds a new one if there are not enough.
-- Input: x, y, z: the position of the block. size: 1 is as large as a block. colour: with alpha, so 0xRRGGBBAA.
local function drawBox(x, y, z, size, colour)
  used = used + 1
  local box = boxes[used]
  if not box then
    box = origin.addBox(0, 0, 0)
    box.setDepthTested(false) -- Makes the box visible through walls
    boxes[used] = box
  end
  box.setSize(size, size, size)
  -- The position of a box is its corner. Move it by half of the space that is left, so that it is in the middle.
  box.setPosition(x + (1 - size) / 2, y + (1 - size) / 2, z + (1 - size) / 2)
  box.setColour(colour)
end

-- The title of the list. All of the list is in one group, so you can move it by changing these two numbers.
local list = canvas.addGroup({ 8, 60 })
list.addRectangle(0, 0, 104, 15, 0x08121EE0) -- The background
list.addRectangle(0, 0, 104, 1, 0x35D6F0FF) -- A thin line at the top
list.addText({ 6, 4 }, "Ores nearby", 0x35D6F0FF)
-- The lines of the list. Each one is a table with four objects: back, icon, text and count.
local lines = {}

-- Scans once, and changes the boxes and the list to what it found.
local function update()
  -- Block positions are relative to the block our head is in, while the canvas is relative to our exact position.
  -- withinBlock tells where in that block our eyes are. Move the origin back by that much, to the corner of the block.
  local blocks, head = neuralInterface.scan(), neuralInterface.getMetaOwner().withinBlock
  origin.recenter(-head.x, -head.y, -head.z)

  used = 0 -- All boxes of the last time can be used again
  -- "counts" has how many there are of each ore, and "names" is a list of the ores we found
  local counts, names = {}, {}
  for _, block in pairs(blocks) do
    -- Get the name of the ore: "minecraft:deepslate_iron_ore" and "minecraft:iron_ore" both become "iron".
    -- match returns the part between the brackets, or nil if the name does not look like this.
    local name = block.name:match(":deepslate_(.+)_ore$")
      or block.name:match(":nether_(.+)_ore$")
      or block.name:match(":(.+)_ore$")
    if name and ores[name] then
      -- A small box inside a larger one looks like it glows.
      -- "* 256" makes room for two more digits at the end of the colour, and the last number fills them with the alpha.
      drawBox(block.x, block.y, block.z, 0.95, ores[name][1] * 256 + 0x50)
      drawBox(block.x, block.y, block.z, 0.55, ores[name][1] * 256 + 0xB0)
      if not counts[name] then names[#names + 1] = name end -- The first one of this kind
      counts[name] = (counts[name] or 0) + 1
    end
  end
  -- Remove the boxes that we do not need now. Start at the end, because the boxes at the start are in use.
  for i = #boxes, used + 1, -1 do table.remove(boxes).remove() end

  -- Put the ore with the highest count first. If two counts are the same, use the order of the alphabet.
  -- Without that, those two could change places all the time.
  table.sort(names, function(first, second)
    return counts[first] > counts[second] or counts[first] == counts[second] and first < second
  end)

  -- Fill in the lines of the list. As with the boxes, use the lines that exist, and add new ones if needed.
  for i, name in ipairs(names) do
    local line = lines[i]
    if not line then
      local y = 3 + i * 12 -- Each line is 12 high, and the first one is below the title
      line = {
        back = list.addRectangle(0, y, 104, 12, 0x08121EB0), icon = list.addItem({ 5, y + 1 }, "minecraft:coal", 0.6),
        text = list.addText({ 18, y + 2 }, ""), count = list.addText({ 0, 0 }, "", 0xFFFFFFFF),
      }
      lines[i] = line
    end
    local count = tostring(counts[name])
    line.icon.setItem("minecraft:" .. ores[name][2])
    line.text.setText(name)
    line.text.setColour(ores[name][1] * 256 + 0xFF) -- An alpha of FF is completely solid
    line.count.setText(count)
    -- A digit is 6 wide. Longer numbers start further to the left, so that all of them end at the same place.
    line.count.setPosition(99 - #count * 6, 5 + i * 12)
  end
  -- Remove the lines that are left over from the last time, with all four objects in them
  while #lines > #names do
    for _, object in pairs(table.remove(lines)) do object.remove() end
  end
end

while true do
  update()
  sleep(0.1)
end
