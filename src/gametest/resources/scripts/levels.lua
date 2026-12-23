-- Upgraded modules have a longer range, but need energy.
local p = peripheral.find("manipulator")
-- Level 2 increases the range from 8 to 14
p.getBlockMeta(14, 0, 0)
expectError("X coordinate out of bounds (between -14 and 14)", p.getBlockMeta, 15, 0, 0)

local start = os.epoch("utc")
local count = 0
for _ in pairs(p.scan()) do count = count + 1 end
expect(count, 29 ^ 3, "blocks")

-- Each scan costs 100 energy. We start with 250, and regain 10 each tick: 4 more scans need at least 25 ticks.
for _ = 1, 4 do p.scan() end
local time = os.epoch("utc") - start
expect(time >= 1000, true, "time for 5 scans (" .. time .. "ms)")
expect(time < 6000, true, "time for 5 scans (" .. time .. "ms)")
