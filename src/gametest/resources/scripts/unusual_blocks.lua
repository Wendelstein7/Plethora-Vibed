-- Looks at every block in the game, of which the test places a few at a time.
local p = peripheral.find("manipulator")

local function check(block)
  local meta = p.getBlockMeta(block.x, block.y, block.z)
  local name = block.name
  if not block.fragile or meta.name ~= "minecraft:air" then expect(meta.name, name, "name") end
  expect(type(meta.displayName), "string", name .. " displayName")
  expect(type(meta.hardness), "number", name .. " hardness")
  expect(type(meta.colour), "number", name .. " colour")
  for k, v in pairs(meta.state) do
    expect(type(k), "string", name .. " state")
    expect(type(v) ~= "table", true, name .. " " .. k)
  end
end

local count, batches = 0, 0
test.put("batches", batches)
while true do
  local _, blocks = os.pullEvent("blocks")
  if #blocks == 0 then break end
  local tasks = {}
  for i, block in ipairs(blocks) do tasks[i] = function() check(block) end end
  parallel.waitForAll(table.unpack(tasks))
  expect(#p.scan(), 17 ^ 3, "scan")
  count, batches = count + #blocks, batches + 1
  test.put("batches", batches)
end
expect(count > 1000, true, "blocks (" .. count .. ")")
