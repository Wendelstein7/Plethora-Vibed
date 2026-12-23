-- Two computers run this at once, using the same manipulator.
local p = peripheral.find("manipulator")
local scanner = p.filterModules("plethora:scanner")
for i = 1, 30 do
  local results = {}
  parallel.waitForAll(
    function() results[1] = p.getMetaByID(cow).name end,
    function() results[2] = scanner.getBlockMeta(0, -1, 0).name end,
    function() results[3] = #scanner.scan() end,
    function() results[4] = p.getBlockMeta(0, 0, 0).name end
  )
  expectAll("results " .. i, { "Cow", "minecraft:smooth_stone", 17 ^ 3, "plethora:manipulator_mark_2" }, table.unpack(results, 1, 4))
end
test.put("done", true)
-- Other computers can still use the manipulator after this one is turned off
if first then os.shutdown() end
for _ = 1, 20 do expect(p.getMetaByID(cow).name, "Cow", "after the other computer was turned off") end
