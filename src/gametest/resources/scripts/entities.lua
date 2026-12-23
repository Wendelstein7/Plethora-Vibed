-- Checks the metadata of all sorts of entities. The "ids" table contains their UUIDs.
local p = peripheral.find("manipulator")
local function get(name) return p.getMetaByID(ids[name]) or error("No entity " .. name) end

local zombie = get("zombie")
expect(zombie.key, "minecraft:zombie_villager", "key")
expect(zombie.name, "Zombie Villager", "name")
expect(zombie.displayName, "Bob", "displayName")
expect(zombie.id, ids.zombie, "id")
expect(zombie.isChild, true, "isChild")
expect(zombie.isAlive, true, "isAlive")
expect(zombie.isDead, false, "isDead")
expect(zombie.isRiding, true, "isRiding")
expect(zombie.armor.helmet.getMetadata().name, "minecraft:diamond_helmet", "helmet")
expect(zombie.armor.helmet.getMetadata().material, "diamond", "helmet material")
expect(zombie.armor.boots, nil, "boots")
expect(zombie.heldItem.getMetadata().name, "minecraft:iron_sword", "heldItem")
expect(zombie.offhandItem, nil, "offhandItem")
expect(zombie.potionEffects[1], "Glowing", "potionEffects")
expect(get("chicken").isRiding, false, "chicken.isRiding")

local sheep = get("sheep")
expect(sheep.woolColour, "light_blue", "woolColour")
expect(sheep.woolColor, "light_blue", "woolColor")
expect(sheep.maxHealth, 8, "maxHealth")
expect(sheep.health, 3, "health")
expect(sheep.isInWater, true, "isInWater")
expect(sheep.isWet, true, "isWet")
expect(sheep.yaw, 90, "yaw")
expect(sheep.pitch, -45, "pitch")
-- Positions are those of the entity's eyes, relative to the middle of the manipulator
expect(sheep.x, 3, "x")
expect(sheep.z, 3, "z")
expect(sheep.y > 0 and sheep.y < 1.5, true, "y")
expect(sheep.withinBlock.x, 0.5, "withinBlock")

expect(p.getMetaByName("Zombie Villager").id, ids.zombie, "by name")
expect(p.getMetaByName("minecraft:zombie_villager").id, ids.zombie, "by key")
expect(p.getMetaByName("Ender Dragon"), nil, "unknown name")

local item = get("item")
expect(item.item.name, "minecraft:cooked_beef", "item")
expect(item.item.count, 5, "item count")
expect(item.item.hunger, 8, "item hunger")
expect(item.health, nil, "items have no health")

local found = {}
for _, entity in pairs(p.sense()) do found[entity.id] = entity end
for name, id in pairs(ids) do expect(found[id] and found[id].id, id, "sense " .. name) end
expect(found[ids.sheep].x, 3, "sense x")
expect(found[ids.sheep].yaw, 90, "sense yaw")

expectError("string expected, got nil", p.getMetaByName)
expectError("Invalid UUID", p.getMetaByID, "not a uuid")
expect(p.getMetaByID("00000000-0000-0000-0000-000000000000"), nil, "unknown UUID")

-- Items in an entity's metadata can be looked at later on, but not after the entity has gone
test.put("remove", true)
while p.getMetaByID(ids.item) do sleep(0) end
expect(p.getMetaByID(ids.item), nil, "removed item")
