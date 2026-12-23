-- Swaps upgrades while they're in use.
turtle.select(1) turtle.equipLeft()
local scanner = peripheral.wrap("left")
local function at(x, y, z)
  for _, block in pairs(scanner.scan()) do
    if block.x == x and block.y == y and block.z == z then return block.name end
  end
end
expect(at(0, 0, 3), "minecraft:gold_block", "before moving")

-- The same peripheral can be used after moving
assert(turtle.forward())
expect(at(0, 0, 2), "minecraft:gold_block", "after moving")
expect(scanner.getBlockMeta(0, 0, 2).name, "minecraft:gold_block", "getBlockMeta after moving")
expect(scanner.getBlockMeta(0, 0, 0).name, "computercraft:turtle_advanced", "ourselves")
turtle.turnLeft()
expect(at(0, 0, 2), "minecraft:gold_block", "after turning")
turtle.turnRight()

-- Move while scanning
local scans = 0
parallel.waitForAll(function()
  for _ = 1, 3 do assert(turtle.up()) assert(turtle.down()) end
end, function()
  for _ = 1, 10 do
    local found = false
    for _, block in pairs(scanner.scan()) do
      if block.x == 0 and block.z == 2 and block.name == "minecraft:gold_block" then found = true end
    end
    expect(found, true, "while moving")
    scans = scans + 1
  end
end)
expect(scans, 10, "scans")

-- Replace the scanner with a sensor
turtle.select(2)
assert(turtle.equipLeft())
expect(turtle.getItemDetail(2).name, "plethora:module_scanner", "old upgrade")
expect(peripheral.getType("left"), "plethora:sensor", "new upgrade")
expect(pcall(scanner.scan), false, "using the old upgrade")
local sensor = peripheral.wrap("left")
local seen = {}
for _, entity in pairs(sensor.sense()) do seen[entity.id] = entity end
expect(seen[pig] and seen[pig].key, "minecraft:pig", "pig")

-- Swap back and forth, while another program is using it
local errors, ok = 0, 0
parallel.waitForAny(function()
  for _ = 1, 6 do assert(turtle.equipLeft()) sleep(0.1) end
end, function()
  while true do
    if pcall(peripheral.call, "left", "sense") then ok = ok + 1 else errors = errors + 1 end
    sleep(0)
  end
end)
expect(ok > 0, true, "successful calls")
expect(errors > 0, true, "failed calls")
expect(peripheral.getType("left"), "plethora:sensor", "type")

-- Two modules of the same kind
turtle.select(3)
assert(turtle.equipRight())
expect(peripheral.getType("right"), "plethora:sensor", "right")
expect(#peripheral.getNames(), 2, "peripherals")
local a, b
parallel.waitForAll(function() a = peripheral.call("left", "sense") end, function() b = peripheral.call("right", "sense") end)
expect(#a > 0 and #a == #b, true, "both see the same")
