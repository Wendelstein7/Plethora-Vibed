-- Looks at everything around, whatever it is. "ids" contains the UUIDs of all sorts of entities.
local p = peripheral.find("manipulator")
local seen = {}
for _, entity in pairs(p.sense()) do seen[entity.id] = entity end

-- Check that everything in a table can be used (and so saved to a file)
local function check(what, value, depth)
  expect(depth < 10, true, "depth of " .. what)
  if type(value) == "number" then expect(value == value, true, what .. " is not a number") end
  if type(value) ~= "table" then return end
  if type(value.getMetadata) == "function" then return check(what .. ".getMetadata()", value.getMetadata(), depth + 1) end
  for k, v in pairs(value) do check(what .. "." .. tostring(k), v, depth + 1) end
end

for name, id in pairs(ids) do
  expect(seen[id] ~= nil, true, "sense " .. name)
  local meta = p.getMetaByID(id)
  expect(meta ~= nil, true, "getMetaByID " .. name)
  expect(meta.key, seen[id].key, name)
  check(name, meta, 0)
end

local stand = p.getMetaByID(ids.armor_stand)
expect(stand.armor.chestplate.getMetadata().name, "minecraft:diamond_chestplate", "armour stand")
expect(stand.heldItem.getMetadata().name, "minecraft:stick", "armour stand")
expect(p.getMetaByID(ids.villager).displayName, "Trader Joe", "villager")
expect(p.getMetaByID(ids.villager).isSleeping, false, "villager")
expect(p.getMetaByID(ids.boat).health, nil, "boat")
expect(p.getMetaByID(ids.skeleton).isRiding, true, "skeleton")
expect(p.getMetaByID(ids.spider).isRiding, false, "spider")
expect(p.getMetaByID(ids.end_crystal).name, "End Crystal", "end crystal")
expect(p.getMetaByID(ids.ender_dragon).maxHealth, 200, "ender dragon")

expect(p.getMetaByID(player).name, "test-mock-player", "player")
expect(p.getMetaByID(player).heldItemSlot, 3, "heldItemSlot")
expect(p.getMetaByID(player).trinkets.head ~= nil, hasTrinkets, "player's trinkets")
expect(p.getMetaByID(spectator), nil, "spectator")
expect(seen[spectator], nil, "spectator")
