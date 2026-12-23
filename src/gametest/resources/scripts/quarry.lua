-- Clears an area, using a scanner to only go to where there are blocks. Throws away all junk.
turtle.select(1) turtle.equipLeft()
turtle.select(2) turtle.equipRight()
local scanner = peripheral.wrap("left")
local junk = { ["minecraft:cobblestone"] = true, ["minecraft:dirt"] = true }

local pos, dir = { x = 0, y = 0, z = 0 }, 0
local dirs = { [0] = { 0, 1 }, { -1, 0 }, { 0, -1 }, { 1, 0 } } -- South, west, north, east
local moves, dug = 0, 0

local function turnTo(target)
  while dir ~= target do turtle.turnRight() dir = (dir + 1) % 4 end
end

local function move(dig, detect, go)
  if detect() then assert(dig()) dug = dug + 1 end
  assert(go())
  moves = moves + 1
end

local function goTo(x, y, z)
  while pos.z < z do turnTo(0) move(turtle.dig, turtle.detect, turtle.forward) pos.z = pos.z + 1 end
  while pos.y < y do move(turtle.digUp, turtle.detectUp, turtle.up) pos.y = pos.y + 1 end
  while pos.y > y do move(turtle.digDown, turtle.detectDown, turtle.down) pos.y = pos.y - 1 end
  while pos.x < x do turnTo(3) move(turtle.dig, turtle.detect, turtle.forward) pos.x = pos.x + 1 end
  while pos.x > x do turnTo(1) move(turtle.dig, turtle.detect, turtle.forward) pos.x = pos.x - 1 end
  while pos.z > z do turnTo(2) move(turtle.dig, turtle.detect, turtle.forward) pos.z = pos.z - 1 end
end

-- Finds the closest block which is left. The scanner always sees the world from where the turtle is now.
local function closest()
  local best, bestDistance, left = nil, math.huge, 0
  for _, block in pairs(scanner.scan()) do
    local x, y, z = pos.x + block.x, pos.y + block.y, pos.z + block.z
    local isBlock = block.name ~= "minecraft:air" and block.name ~= "computercraft:turtle_advanced"
    if isBlock and x >= -1 and x <= 1 and y >= 0 and y <= 3 and z >= 1 and z <= 4 then
      left = left + 1
      local distance = math.abs(block.x) + math.abs(block.y) + math.abs(block.z)
      if distance < bestDistance then best, bestDistance = { x, y, z }, distance end
    end
  end
  return best, left
end

local target, total = closest()
expect(total, blocks, "blocks to dig")
while target do
  goTo(table.unpack(target))
  for slot = 1, 16 do
    local item = turtle.getItemDetail(slot)
    if item and junk[item.name] then turtle.select(slot) assert(turtle.dropUp()) end
  end
  target = closest()
end
goTo(0, 0, 0)

expect(dug, blocks, "dug")
expect(moves < 48, true, "moves (" .. moves .. ")")
local found = {}
for slot = 1, 16 do
  local item = turtle.getItemDetail(slot)
  if item then found[item.name] = (found[item.name] or 0) + item.count end
end
expect(keys(found), "minecraft:diamond minecraft:emerald", "items")
