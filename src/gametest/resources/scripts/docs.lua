-- Records real metadata, which is used as an example in the documentation.
local ni = peripheral.wrap("back")

-- Items are objects with methods, which we can't write to a file.
local function copy(value)
  if type(value) ~= "table" then return value end
  if value.getMetadata then return { ["@item"] = value.getMetadata().name } end
  local out = {}
  for k, v in pairs(value) do out[k] = copy(v) end
  return out
end

test.put("player", copy(ni.getMetaOwner()))
test.put("sheep", copy(ni.getMetaByID(ids.sheep)))
test.put("dropped", copy(ni.getMetaByID(ids.item)))
for _, entity in pairs(ni.sense()) do
  if entity.id == ids.sheep then test.put("sensed", copy(entity)) end
end

for name, position in pairs { furnace = { 1, -1, 3 }, sign = { 0, -1, 3 }, beehive = { -1, -1, 3 } } do
  test.put(name, copy(ni.getBlockMeta(table.unpack(position))))
end
for _, block in pairs(ni.scan()) do
  if block.x == 1 and block.y == -1 and block.z == 3 then test.put("scanned", copy(block)) end
end

local inventory = ni.getInventory()
for name, slot in pairs(items) do test.put("item_" .. name, copy(inventory.getItemDetail(slot))) end
