-- Uses a bound introspection module to move junk out of a player's inventory, and to keep them stocked with food.
local manipulator = peripheral.find("manipulator")
local player = manipulator.getInventory()
local chest = peripheral.wrap("top")
expect(manipulator.getName(), "test-mock-player", "getName")

local junk = { ["minecraft:cobblestone"] = true, ["minecraft:dirt"] = true }
local moved = 0
for slot, item in pairs(player.list()) do
  if junk[item.name] then moved = moved + player.pushItems("top", slot) end
end
expect(moved, 74, "moved")

local food = 0
for _, item in pairs(player.list()) do if item.name == "minecraft:bread" then food = food + item.count end end
expect(food, 2, "food")
for slot, item in pairs(chest.list()) do
  if item.name == "minecraft:bread" then food = food + player.pullItems("top", slot, 16 - food, 9) end
end
expect(food, 16, "new food")
expect(player.getItemDetail(9).count, 14, "bread in slot 9")

-- Other items were left alone
expect(player.getItemDetail(1).name, "minecraft:diamond_sword", "sword")
expect(player.getItemLimit(1), 1, "sword limit")
expect(player.getItemLimit(36), 64, "bread limit")
expect(player.getItemLimit(2), 99, "limit of an empty slot")
expect(player.size(), 36, "size")

-- The ender chest works in the same way
local ender = manipulator.getEnder()
expect(ender.list()[4].name, "minecraft:emerald", "ender chest")
expect(ender.pushItems("top", 4, 2), 2, "push from the ender chest")
expect(ender.list()[4].count, 1, "left in the ender chest")

expectError("Target 'nowhere' does not exist", player.pushItems, "nowhere", 1)
expectError("From slot out of range", player.pushItems, "top", 100)
