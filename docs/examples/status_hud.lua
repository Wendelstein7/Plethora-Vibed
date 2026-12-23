-- Shows your health, food, armour and what you're holding.
-- Needs overlay glasses, a sensor and an introspection module.
local ni = peripheral.wrap("back")
local canvas = ni.canvas()
canvas.clear()
local panel = canvas.addGroup({ 8, 100 })
panel.addRectangle(-4, -4, 120, 62, 0x101010C0)

local function bar(y, colour, item)
  panel.addItem({ 0, y - 3 }, item, 0.8)
  panel.addRectangle(16, y, 80, 7, 0x404040FF)
  return { bar = panel.addRectangle(16, y, 0, 7, colour), text = panel.addText({ 100, y }, "", 0xFFFFFFFF, 0.8) }
end
local health, food = bar(0, 0xE02020FF, "minecraft:golden_apple"), bar(14, 0xC08030FF, "minecraft:cooked_beef")
local held, icon = panel.addText({ 18, 30 }, "", 0xFFFFFFFF), nil
local slots = {}

local function update()
  local owner = ni.getMetaOwner()
  health.bar.setSize(80 * owner.health / owner.maxHealth, 7)
  health.text.setText(("%d"):format(math.ceil(owner.health)))
  food.bar.setSize(80 * owner.food.hunger / 20, 7)
  food.text.setText(tostring(owner.food.hunger))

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
