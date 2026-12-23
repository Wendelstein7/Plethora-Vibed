-- Is run again after the turtle has been broken and placed elsewhere.
if not fs.exists("installed") then
  turtle.select(1) turtle.equipLeft()
  turtle.select(2) turtle.equipRight()
  fs.open("installed", "w").close()
  local scanner = peripheral.wrap("left")
  test.put("break", true)
  while true do scanner.scan() end
end

expect(peripheral.getType("left"), "plethora:scanner", "left")
expect(peripheral.getType("right"), "plethora:introspection", "right")
local emerald
for _, block in pairs(peripheral.call("left", "scan")) do
  if block.name == "minecraft:emerald_block" and math.abs(block.x) + math.abs(block.y) + math.abs(block.z) == 1 then emerald = block end
end
expect(emerald ~= nil, true, "emerald")
expect(turtle.getFuelLevel(), 1000, "fuel")
turtle.select(1)
assert(turtle.equipLeft())
expect(turtle.getItemDetail(1).name, "plethora:module_scanner", "scanner")
