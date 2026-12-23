-- Keeps references to items and methods for longer than the things they belong to.
local p = peripheral.find("manipulator")
local zombie = p.getMetaByID(ids.zombie)
local helmet = zombie.armor.helmet
expect(helmet.getMetadata().name, "minecraft:iron_helmet", "helmet")
expect(helmet.getMetadata().damage, 0, "helmet damage")

test.put("change", true)
sleep(0.3)
-- This remains the item which we looked at earlier
expect(helmet.getMetadata().name, "minecraft:iron_helmet", "old helmet")
expect(p.getMetaByID(ids.zombie).armor.helmet.getMetadata().name, "minecraft:golden_helmet", "new helmet")

test.put("remove", true)
sleep(0.3)
expect(p.getMetaByID(ids.zombie), nil, "zombie")
expectError("The entity is no longer there", helmet.getMetadata)

local filtered = p.filterModules("plethora:sensor")
expect(type(filtered.sense()), "table", "filtered")
test.put("break", true)
sleep(0.3)
expect(pcall(filtered.sense), false, "after breaking the manipulator")
expect(pcall(helmet.getMetadata), false, "after breaking the manipulator")
