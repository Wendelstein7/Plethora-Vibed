-- Harvests and replants all fully-grown crops in a field, which are found using a scanner.
turtle.select(1) turtle.equipLeft()
turtle.select(2) turtle.equipRight()
local scanner = peripheral.wrap("left")
local crops = { ["minecraft:wheat"] = { 7, 3 }, ["minecraft:carrots"] = { 7, 4 }, ["minecraft:beetroots"] = { 3, 5 } }

local x, z = 0, 0
local function goTo(tx, tz)
  while z < tz do assert(turtle.forward()) z = z + 1 end
  while z > tz do assert(turtle.back()) z = z - 1 end
  if x ~= tx then
    local right = tx < x -- Facing south, west is to the right
    if right then turtle.turnRight() else turtle.turnLeft() end
    while x ~= tx do assert(turtle.forward()) x = x + (right and -1 or 1) end
    if right then turtle.turnLeft() else turtle.turnRight() end
  end
end

local ripe, unripe = {}, 0
for _, block in pairs(scanner.scan()) do
  local crop = crops[block.name]
  if crop and block.y == -1 and math.abs(block.x) <= 2 and block.z >= 1 and block.z <= 4 then
    if block.state.age == crop[1] then ripe[#ripe + 1] = { block.x, block.z, crop[2], block.name } else unripe = unripe + 1 end
  end
end
expect(#ripe, 7, "ripe crops")
expect(unripe, 13, "unripe crops")
table.sort(ripe, function(a, b) if a[2] ~= b[2] then return a[2] < b[2] end return a[1] < b[1] end)

for _, crop in ipairs(ripe) do
  goTo(crop[1], crop[2])
  local _, block = turtle.inspectDown()
  expect(block.name, crop[4], "crop")
  assert(turtle.digDown())
  while turtle.suckDown() do end
  turtle.select(crop[3])
  assert(turtle.placeDown())
  expect(scanner.getBlockMeta(0, -1, 0).state.age, 0, "replanted")
end
goTo(0, 0)
