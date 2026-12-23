-- Sorts everything a player carries into chests, which are connected by wired modems.
sleep(0.5) -- Wait for the network to be connected
local manipulator = peripheral.find("manipulator")
local manipulatorName = peripheral.getName(manipulator)
expect(manipulatorName:find("^manipulator_%d+$") ~= nil, true, "remote name " .. manipulatorName)
local ores, misc = peripheral.find("minecraft:barrel"), peripheral.find("minecraft:chest")
local inventory, equipment, ender = manipulator.getInventory(), manipulator.getEquipment(), manipulator.getEnder()

-- Everything is found, and moved to the right place
local moved = 0
for slot in pairs(inventory.list()) do
  local item = inventory.getItemDetail(slot)
  local target = item.tags["c:gems"] and ores or misc
  local count = inventory.pushItems(peripheral.getName(target), slot)
  expect(count, item.count, item.name)
  moved = moved + count
end
expect(moved, 34 * 64 + 1 + 5, "moved")
expect(next(inventory.list()), nil, "inventory is empty")
expect(#ores.list(), 1, "gems")
expect(ores.getItemDetail(1).count, 5, "gems")

-- Put on some armour. This only fits in the right slot, and can't be stacked.
local boots
for slot, item in pairs(misc.list()) do if item.name == "minecraft:iron_boots" then boots = slot end end
expect(equipment.pullItems(peripheral.getName(misc), boots, 1, 6), 0, "boots as a helmet")
expect(equipment.pullItems(peripheral.getName(misc), boots, 1, 3), 1, "put on boots")
expect(equipment.list()[3].name, "minecraft:iron_boots", "boots")

-- The ender chest can be used from anywhere
local name = peripheral.getName(misc)
expect(ender.pullItems(name, 1, 10), 10, "into the ender chest")
expect(ender.list()[1].count, 10, "ender chest")
expect(ender.pushItems(name, 1, 3), 3, "out of the ender chest")

-- Methods of the player's inventory
expect(inventory.pullItems(name, 1, 7, 5), 7, "back to the player")
expect(inventory.drop(5, 2), 2, "drop")
expect(inventory.list()[5].count, 5, "left")
