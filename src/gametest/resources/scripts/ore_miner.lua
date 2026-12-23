-- Uses a scanner to find all diamond ore in front of the turtle, mines it, and returns home.
turtle.select(1) turtle.equipLeft()
turtle.select(2) turtle.equipRight()
turtle.select(1)

local function inArea(x, y, z) return x >= -2 and x <= 3 and y >= 0 and y <= 3 and z >= 1 and z <= 5 end

local pos, dir = { x = 0, y = 0, z = 0 }, 0
local dirs = { [0] = { 0, 1 }, { -1, 0 }, { 0, -1 }, { 1, 0 } } -- South, west, north, east

local function findOres()
  local ores = {}
  for _, block in pairs(peripheral.call("left", "scan")) do
    local x, y, z = pos.x + block.x, pos.y + block.y, pos.z + block.z
    if block.x == 0 and block.y == 0 and block.z == 0 then
      expect(block.name, "computercraft:turtle_advanced", "the turtle itself")
    elseif block.name == "minecraft:diamond_ore" and inArea(x, y, z) then
      ores[#ores + 1] = { x = x, y = y, z = z }
    end
  end
  return ores
end

local function face(target)
  while dir ~= target do turtle.turnRight() dir = (dir + 1) % 4 end
end

local function step(target)
  face(target)
  while turtle.detect() do assert(turtle.dig()) end
  assert(turtle.forward())
  pos.x, pos.z = pos.x + dirs[dir][1], pos.z + dirs[dir][2]
end

local function goTo(x, y, z)
  while pos.y < y do turtle.digUp() assert(turtle.up()) pos.y = pos.y + 1 end
  while pos.x < x do step(3) end
  while pos.x > x do step(1) end
  while pos.z < z do step(0) end
  while pos.z > z do step(2) end
  while pos.y > y do turtle.digDown() assert(turtle.down()) pos.y = pos.y - 1 end
end

local ores = findOres()
expect(#ores, 3, "ores")
for _, ore in ipairs(ores) do goTo(ore.x, ore.y, ore.z) end

-- We've moved, so the scanner should see the world from our new position
expect(#findOres(), 0, "ores after mining")

goTo(0, 0, 0)
face(0)

local diamonds = 0
for slot = 1, 16 do
  local item = turtle.getItemDetail(slot)
  if item and item.name == "minecraft:diamond" then diamonds = diamonds + item.count end
end
expect(diamonds, 3, "diamonds")
