-- Queues a lot more shots than there is energy for. Other calls should not have to wait for these.
local p = peripheral.find("manipulator")
local shots = {}
for i = 1, 150 do shots[i] = function() p.fire(0, -90, 5) end end
parallel.waitForAny(function() parallel.waitForAll(table.unpack(shots)) end, function()
  sleep(1)
  local slowest = 0
  for _ = 1, 20 do
    local start = os.clock()
    expect(p.getBlockMeta(0, 0, 0).name, "plethora:manipulator_mark_2", "getBlockMeta")
    slowest = math.max(slowest, os.clock() - start)
  end
  expect(slowest <= 0.5, true, "slowest call (" .. slowest .. "s)")
end)
