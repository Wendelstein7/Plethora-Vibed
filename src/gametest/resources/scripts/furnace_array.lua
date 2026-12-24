-- Divides ore and fuel over some furnaces, and monitors their progress. Everything is connected by wired modems.
sleep(0.5) -- Wait for the network to be connected
local furnaces = { peripheral.find("minecraft:furnace") }
local blast = peripheral.find("minecraft:blast_furnace")
furnaces[#furnaces + 1] = blast
expect(#furnaces, 3, "furnaces")
local chest = peripheral.find("minecraft:chest")

for _, furnace in ipairs(furnaces) do
  expect(furnace.getRemainingBurnTime(), 0, "initial getRemainingBurnTime")
  expect(chest.pushItems(peripheral.getName(furnace), 1, 1, 1), 1, "ore")
  expect(chest.pushItems(peripheral.getName(furnace), 2, 1, 2), 1, "fuel")
end

-- Each call takes a tick, so the values are not from exactly the same moment
local last, seen, done = {}, 0, 0
while done < #furnaces do
  for i, furnace in ipairs(furnaces) do
    if last[i] ~= true then
      if furnace.list()[3] then
        expect(chest.pullItems(peripheral.getName(furnace), 3), 1, "ingot")
        expect(furnace.getCookTime(), 0, "getCookTime afterwards")
        last[i] = true
        done = done + 1
      else
        local cook, burn, total = furnace.getCookTime(), furnace.getRemainingBurnTime(), furnace.getBurnTime()
        local after = furnace.getCookTime() -- Time may pass between these calls
        if cook > 0 then
          -- Blast furnaces are twice as fast, but fuel also only lasts for half as long
          expect(total, furnace == blast and 800 or 1600, "getBurnTime")
          expect(cook <= (furnace == blast and 100 or 200), true, "getCookTime " .. cook)
          if after >= cook then
            local progress = total - burn
            expect(progress >= cook - 3 and progress <= after + 3, true, "progress " .. progress .. " from " .. cook .. " to " .. after)
          end
          if cook > (last[i] or 0) then seen = seen + 1 end
        end
        last[i] = cook
      end
    end
  end
  sleep(0.1)
end
expect(seen > 10, true, "measurements (" .. seen .. ")")
