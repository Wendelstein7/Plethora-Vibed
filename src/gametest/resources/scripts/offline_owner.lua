-- The player who a module is bound to leaves, and joins again.
local p = peripheral.find("manipulator")
if joinsLater then
  expectError("Player is not online", p.getInventory)
  test.put("join", true)
  sleep(0.2)
end

local inventory, ender = p.getInventory(), p.getEnder()
expect(inventory.list()[1].count, 5, "online")
expect(p.getMetaOwner().food.hunger, 20, "online")

test.put("leave", true)
sleep(0.2)
expectError("Player is not online", p.getInventory)
expectError("Player is not online", p.getEnder)
expectError("Player is not online", p.getEquipment)
expectError("Cannot find entity", p.getMetaOwner)
expect(p.getID(), id, "getID")
expect(p.getName(), "test-mock-player", "getName")

-- All other modules still work
expect(p.hasModule("plethora:sensor"), true, "hasModule")
expect(type(p.sense()), "table", "sense")

-- Objects from before do not work either. No items should be lost.
expectError("no longer there", inventory.list)
expectError("no longer there", inventory.getItemDetail, 1)
expectError("no longer there", inventory.pushItems, "top", 1)
expectError("no longer there", inventory.pullItems, "top", 1)
expectError("no longer there", inventory.consume, 1)
expectError("no longer there", inventory.drop, 1)
expectError("no longer there", ender.list)
expectError("no longer there", ender.pullItems, "top", 1)

test.put("rejoin", true)
sleep(0.2)
expect(p.getInventory().list()[1].count, 5, "joined again")
expect(inventory.pushItems("top", 1, 2), 2, "using the old object")
expect(inventory.list()[1].count, 3, "using the old object")
expect(inventory.consume(2), true, "consume")
expect(inventory.drop(1, 1), 1, "drop")
