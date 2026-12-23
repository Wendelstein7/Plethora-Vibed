-- Plants a tree, grows it using bone meal, cuts it down and plants another one.
turtle.select(1) turtle.equipLeft()
turtle.select(2) turtle.equipRight()
local kinetic = peripheral.wrap("left")

local function count(name)
  local total = 0
  for slot = 1, 16 do
    local item = turtle.getItemDetail(slot)
    if item and item.name == name then total = total + item.count end
  end
  return total
end

local function grow()
  turtle.select(3)
  assert(turtle.place())
  turtle.select(4)
  local uses = 0
  while true do
    local ok, block = turtle.inspect()
    expect(ok, true, "sapling")
    if block.name == "minecraft:oak_log" then return uses end
    expect(block.name, "minecraft:oak_sapling", "plant")
    expect(turtle.getItemCount(4), 64 - uses, "bone meal")
    expectAll("bone meal", { true, "block" }, kinetic.use())
    uses = uses + 1
  end
end

local uses = grow()
expect(uses >= 2, true, "bone meal used (" .. uses .. ")")
expect(turtle.getItemCount(4), 64 - uses, "bone meal left")

local logs, height = 1, 0
assert(turtle.dig("right"))
assert(turtle.forward())
while true do
  local ok, block = turtle.inspectUp()
  if not ok or not block.name:find("^minecraft:oak_") then break end
  if block.name == "minecraft:oak_log" then logs = logs + 1 end
  assert(turtle.digUp("right"))
  assert(turtle.up())
  height = height + 1
end
for _ = 1, height do assert(turtle.down()) end
assert(turtle.back())

expect(logs >= 4, true, "height of the tree (" .. logs .. ")")
expect(count("minecraft:oak_log"), logs, "logs")

-- The ground is still there, so another one can be planted
turtle.select(3)
assert(turtle.place())
expect(select(2, turtle.inspect()).name, "minecraft:oak_sapling", "new sapling")
