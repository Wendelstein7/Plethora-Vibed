-- Hunts all farm animals nearby and collects what they drop, but leaves everyone else alone.
turtle.select(1) turtle.equipLeft()
turtle.select(2) turtle.equipRight()
local sensor, kinetic = peripheral.wrap("left"), peripheral.wrap("right")
local prey = { ["minecraft:cow"] = true, ["minecraft:pig"] = true, ["minecraft:chicken"] = true }

local dir = 0
local function turnTo(target)
  while dir ~= target do turtle.turnRight() dir = (dir + 1) % 4 end
end

local function find(wanted, range)
  local best, distance
  for _, entity in pairs(sensor.sense()) do
    local d = math.max(math.abs(entity.x), math.abs(entity.z))
    if wanted[entity.key] and d < range and (not best or d < distance) then best, distance = entity, d end
  end
  return best
end

-- Turn towards an entity, returning whether it's right in front of us
local function approach(entity)
  local x, z = math.floor(entity.x + 0.5), math.floor(entity.z + 0.5)
  if x == 0 and z == 0 then turtle.back() return false end
  if x ~= 0 then turnTo(x > 0 and 3 or 1) else turnTo(z > 0 and 0 or 2) end
  if math.abs(x) + math.abs(z) <= 1 then return true end
  assert(turtle.forward())
  return false
end

local kills = 0
turtle.select(3) -- The sword
while true do
  local target = find(prey, 7)
  if not target then break end
  while true do
    local entity = sensor.getMetaByID(target.id)
    if not entity then break end
    if approach(entity) then
      local ok, what = kinetic.swing()
      expect(ok, true, "swing " .. tostring(what))
      expect(what, "entity", "swing")
      sleep(0.55)
    end
  end
  kills = kills + 1
  sleep(1) -- Wait for the drops to appear
  while true do
    local item = find({ ["minecraft:item"] = true }, 3)
    if not item then break end
    if approach(item) then turtle.suck() end
  end
end

expect(kills, 3, "kills")
expect(turtle.getItemDetail(3).name, "minecraft:iron_sword", "sword")
test.put("damage", turtle.getItemDetail(3, true).damage)
local loot = {}
for slot = 1, 16 do
  local item = turtle.getItemDetail(slot)
  if item then loot[item.name] = item.count end
end
for _, name in ipairs { "beef", "porkchop", "chicken" } do
  expect((loot["minecraft:" .. name] or 0) > 0, true, name)
end
