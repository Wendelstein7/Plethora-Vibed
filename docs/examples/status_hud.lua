-- Shows your health, food, armour and what you're holding.
-- Needs overlay glasses, a sensor and an introspection module.
local ni = peripheral.wrap("back")
local canvas = ni.canvas()
canvas.clear()
local panel = canvas.addGroup({ 8, 100 })
panel.addRectangle(-5, -7, 124, 70, 0x08121ED0)
panel.addRectangle(-5, -7, 124, 1, 0x35D6F0FF)

local function bar(y, colour, item)
  panel.addItem({ 0, y - 3 }, item, 0.8)
  panel.addRectangle(16, y, 80, 7, 0xFFFFFF20)
  local bar, shine = panel.addRectangle(16, y, 0, 7, colour), panel.addRectangle(16, y, 0, 2, 0xFFFFFF60)
  for i = 1, 9 do panel.addRectangle(16 + i * 8, y, 1, 7, 0x08121EFF) end
  local text = panel.addText({ 101, y }, "", 0xFFFFFFFF)
  return function(value, max)
    local length = 80 * math.min(value / max, 1)
    bar.setSize(length, 7)
    shine.setSize(length, 2)
    text.setText(("%d"):format(math.ceil(value)))
  end
end
local health, food = bar(0, 0xE02020FF, "minecraft:golden_apple"), bar(14, 0xC08030FF, "minecraft:cooked_beef")
local held, icon = panel.addText({ 18, 30 }, "", 0xFFFFFFFF), nil
local slots = {}

local function update()
  local owner = ni.getMetaOwner()
  health(owner.health, owner.maxHealth)
  food(owner.food.hunger, 20)

  local equipment = ni.getEquipment()
  local item = equipment.getItemDetail(1)
  if icon then icon.remove() icon = nil end
  if item then
    icon = panel.addItem({ 0, 26 }, item.name, 0.9)
    local left = item.maxDamage and (" %d%%"):format(100 * (1 - (item.damage or 0) / item.maxDamage)) or (" x" .. item.count)
    held.setText(item.displayName .. left)
  else
    held.setText("Nothing")
  end

  -- Armour, from head to feet
  for i = 1, 4 do
    local armour = equipment.list()[7 - i]
    if slots[i] and (not armour or slots[i].getItem() ~= armour.name) then slots[i].remove() slots[i] = nil end
    if armour and not slots[i] then slots[i] = panel.addItem({ (i - 1) * 18, 42 }, armour.name, 0.9) end
  end
end

while true do
  update()
  sleep(0.1)
end
