-- Makes lots of calls at once. All of them should finish, and with the right result.
local p = peripheral.find("manipulator")
local done = 0
local tasks = {}
for i = 0, 199 do
  local x, z = i % 5 - 2, math.floor(i / 5) % 5 - 2
  tasks[#tasks + 1] = function()
    expect(p.getBlockMeta(x, -1, z).name, (x + z) % 2 == 0 and "minecraft:gold_block" or "minecraft:iron_block", x .. ", " .. z)
    done = done + 1
  end
end
parallel.waitForAll(table.unpack(tasks))
expect(done, 200, "getBlockMeta calls")

-- These cost energy. Shots which are waiting for more energy should not block any other calls.
done, tasks = 0, {}
local other = 0
for _ = 1, 12 do tasks[#tasks + 1] = function() p.fire(0, -90, 5) done = done + 1 end end
parallel.waitForAny(function() parallel.waitForAll(table.unpack(tasks)) end, function()
  while true do p.getBlockMeta(0, -1, 0) other = other + 1 end
end)
expect(done, 12, "shots")
expect(other > 20, true, "other calls (" .. other .. ")")

-- Give up on calls
for _ = 1, 20 do
  parallel.waitForAny(function() for _ = 1, 10 do p.fire(0, -90, 5) end end, function() sleep(0) end)
end
expect(p.getBlockMeta(0, -1, 0).name, "minecraft:gold_block", "afterwards")
