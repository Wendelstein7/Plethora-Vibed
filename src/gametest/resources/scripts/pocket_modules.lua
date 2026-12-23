-- Uses all modules with a pocket computer which someone carries around.
local function equip(name)
  test.put("equip", name) -- The player now has this module, and no others
  sleep(0.2)
  assert(pocket.equipBack())
  expect(peripheral.getType("back"), "plethora:" .. name, "type")
  return peripheral.wrap("back")
end

local introspection = equip("introspection")
expect(introspection.getName(), "test-mock-player", "getName")
expect(introspection.getInventory().list()[21].name, "minecraft:emerald", "inventory")
expect(introspection.getInventory().list()[1].name, "computercraft:pocket_computer_advanced", "the computer itself")

local laser = equip("laser")
laser.fire(0, 0, 5)
expect(pcall(introspection.getName), false, "old upgrade")

local kinetic = equip("kinetic")
kinetic.look(90, 0)
kinetic.launch(0, -90, 1)

local sensor = equip("sensor")
local seen = false
for _, entity in pairs(sensor.sense()) do
  if entity.name == "test-mock-player" then
    seen = true
    -- Positions are those of eyes, but a pocket computer measures from the feet
    assert(entity.y > 1.5 and entity.y < 1.7, "eyes are at " .. entity.y)
  end
end
expect(seen, true, "sees the player")

local scanner = equip("scanner")
expect(scanner.getBlockMeta(0, -1, 0).name, "minecraft:smooth_stone", "getBlockMeta")
