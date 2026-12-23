-- Feeds the player when they're hungry.
local ni = peripheral.wrap("back")
local inventory = ni.getInventory()
expect(ni.getMetaOwner().food.hunger, 9, "hunger")
expect(ni.getMetaOwner().food.hungry, true, "hungry")

local eaten = 0
while ni.getMetaOwner().food.hunger <= 15 do
  local best
  for slot in pairs(inventory.list()) do
    local item = inventory.getItemDetail(slot)
    if item.hunger and (not best or item.hunger > best.hunger) then best = { slot = slot, hunger = item.hunger } end
  end
  assert(best, "No food left")
  expect(inventory.consume(best.slot), true, "consume")
  eaten = eaten + 1
end

-- The steak (8) is better than the carrots (3)
expect(eaten, 1, "eaten")
expect(ni.getMetaOwner().food.hunger, 17, "new hunger")

-- Drinking gives back the bottle
expect(inventory.getItemDetail(12).potion, "minecraft:strength", "potion")
expect(inventory.consume(12), true, "drink")
expect(inventory.getItemDetail(12).name, "minecraft:glass_bottle", "bottle")
expect(ni.getMetaOwner().potionEffects[1], "Strength", "effect")

expect(inventory.consume(5), false, "consume cobblestone")
expect(inventory.consume(20), false, "consume an empty slot")
expectError("Slot out of range", inventory.consume, 37)
