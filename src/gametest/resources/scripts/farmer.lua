-- Uses a kinetic augment to till the ground, grow and harvest wheat, milk a cow and shear a sheep.
turtle.select(1) turtle.equipLeft()
local kinetic = peripheral.wrap("left")

local function use(slot, what, target)
  turtle.select(slot)
  local ok, kind = kinetic.use()
  expect(ok, true, what)
  expect(kind, target, what .. " target")
end

-- In front of us is wheat
local uses = 0
while true do
  local ok, block = turtle.inspect()
  expect(ok and block.name, "minecraft:wheat", "crop")
  if block.state.age == 7 then break end
  use(2, "bone meal", "block")
  uses = uses + 1
  if uses > 7 then error("Bone meal does not work") end
end
expect(turtle.getItemCount(2), 16 - uses, "bone meal used")

turtle.select(5)
local ok, kind = kinetic.swing()
expect(ok, true, "harvest " .. tostring(kind))
expect(turtle.detect(), false, "harvested")
sleep(1) -- Wait for everything to land
while turtle.suck() do end
local wheat = 0
for slot = 1, 16 do
  local item = turtle.getItemDetail(slot)
  if item and item.name == "minecraft:wheat" then wheat = wheat + item.count end
end
expect(wheat, 1, "wheat")

-- To the right is dirt
turtle.turnRight()
use(3, "hoe", "block")
expect(select(2, turtle.inspect()).name, "minecraft:farmland", "tilled")
expect(turtle.getItemDetail(3, true).damage, 1, "hoe damage")

-- Then a cow
turtle.turnRight()
use(4, "milk", "entity")
local milk
for slot = 1, 16 do
  local item = turtle.getItemDetail(slot)
  if item and item.name == "minecraft:milk_bucket" then milk = slot end
end
expect(milk ~= nil, true, "milk")

-- And a sheep
turtle.turnRight()
turtle.select(6)
expect(turtle.getItemDetail().name, "minecraft:shears", "shears")
use(6, "shears", "entity")
expect(turtle.getItemDetail(6, true).damage, 1, "shears damage")
expect(turtle.getItemDetail(6, true).damage, 1, "shears are only used once")
