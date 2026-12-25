-- Shows your health, food, armour and what you're holding.
-- Needs overlay glasses, a sensor and an introspection module.
local neuralInterface = peripheral.wrap("back")
local canvas = neuralInterface.canvas()
canvas.clear() -- Remove what other programs left on the screen

-- Everything is in one group. Change these two numbers to move all of it to another place on your screen.
local panel = canvas.addGroup({ 8, 100 })
panel.addRectangle(-5, -7, 124, 70, 0x08121ED0) -- The background
panel.addRectangle(-5, -7, 124, 1, 0x35D6F0FF) -- A thin line at the top

-- Adds a bar with an icon to the panel.
-- Input: y, how far down the bar is. colour, the colour of the bar. item, the name of the item to use as an icon.
-- Output: a function that changes the bar. Give it the value to show, and the value at which the bar is full.
local function bar(y, colour, item)
  panel.addItem({ 0, y - 3 }, item, 0.8)
  panel.addRectangle(16, y, 80, 7, 0xFFFFFF20) -- The empty part
  -- The full part, with a light line on top of it to make it shine. They have no width yet.
  local bar, shine = panel.addRectangle(16, y, 0, 7, colour), panel.addRectangle(16, y, 0, 2, 0xFFFFFF60)
  for i = 1, 9 do panel.addRectangle(16 + i * 8, y, 1, 7, 0x08121EFF) end -- Dark lines, which divide it in 10 parts
  local text = panel.addText({ 101, y }, "", 0xFFFFFFFF)

  -- This function remembers "bar", "shine" and "text", so each bar has its own function with its own objects
  return function(value, max)
    -- A full bar is 80 wide. math.min stops it from getting longer, such as when you have extra health.
    local length = 80 * math.min(value / max, 1)
    bar.setSize(length, 7)
    shine.setSize(length, 2)
    text.setText(("%d"):format(math.ceil(value))) -- math.ceil rounds up, so you only see 0 when you are dead
  end
end
local health, food = bar(0, 0xE02020FF, "minecraft:golden_apple"), bar(14, 0xC08030FF, "minecraft:cooked_beef")

-- The name and the icon of the item in your hand. There is no icon yet.
local held, icon = panel.addText({ 18, 30 }, "", 0xFFFFFFFF), nil
-- The icons of your armour: 1 is the helmet, and 4 is the boots. A slot without armour is nil.
local slots = {}

-- Reads your health, food and equipment once, and changes everything on the panel.
local function update()
  local owner = neuralInterface.getMetaOwner()
  health(owner.health, owner.maxHealth)
  food(owner.food.hunger, 20)

  -- Slot 1 of your equipment is your main hand. The item is nil if your hand is empty.
  local equipment = neuralInterface.getEquipment()
  local item = equipment.getItemDetail(1)
  if icon then icon.remove() icon = nil end
  if item then
    icon = panel.addItem({ 0, 26 }, item.name, 0.9)
    -- Tools and weapons have a maxDamage. For those, show how much is left as a percentage. For others, show the count.
    -- In a format, %d is a whole number and %% is a percent sign.
    local left = item.maxDamage and (" %d%%"):format(100 * (1 - (item.damage or 0) / item.maxDamage))
      or (" x" .. item.count)
    held.setText(item.displayName .. left)
  else
    held.setText("Nothing")
  end

  -- Armour, from head to feet
  for i = 1, 4 do
    -- The equipment has the boots in slot 3 and the helmet in slot 6. So 7 - i goes from 6 to 3.
    local armour = equipment.list()[7 - i]
    -- Remove the icon if you took the armour off, or if you now wear something else
    if slots[i] and (not armour or slots[i].getItem() ~= armour.name) then slots[i].remove() slots[i] = nil end
    -- Add an icon if there is armour without one. Each icon is 18 further to the right.
    if armour and not slots[i] then slots[i] = panel.addItem({ (i - 1) * 18, 42 }, armour.name, 0.9) end
  end
end

while true do
  update()
  sleep(0.1)
end
