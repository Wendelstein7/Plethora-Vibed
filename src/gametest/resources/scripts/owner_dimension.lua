-- Follows a player who goes to another dimension and back.
local p = peripheral.find("manipulator")
local owner = p.getMetaOwner()
expect(type(owner.x), "number", "position in the same dimension")

test.put("leave", true)
sleep(0.2)
owner = p.getMetaOwner()
expect(owner.id, id, "owner")
expect(owner.x, nil, "position in another dimension")
expect(owner.isAlive, true, "isAlive")
expect(p.getInventory().list()[1].name, "minecraft:cobblestone", "inventory")
expect(p.getInventory().pushItems("top", 1, 3), 3, "pushItems")
expect(p.getMetaByID(id), nil, "not around")

test.put("return", true)
sleep(0.2)
expect(p.getMetaOwner().x, p.getMetaByID(id).x, "back again")
expect(p.getInventory().list()[1].count, 2, "inventory")
