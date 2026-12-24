-- Shows how many of the crops around a manipulator are ripe.
-- Needs a manipulator with a block scanner. Also works on a monitor: monitor top crop_watch
local RIPE = { ["minecraft:wheat"] = 7, ["minecraft:carrots"] = 7, ["minecraft:potatoes"] = 7, ["minecraft:beetroots"] = 3 }

local scanner = peripheral.find("manipulator") or error("No manipulator found", 0)

while true do
  local ripe, total = {}, {}
  for _, block in ipairs(scanner.scan()) do
    local age = RIPE[block.name]
    if age then
      total[block.name] = (total[block.name] or 0) + 1
      if block.state.age == age then ripe[block.name] = (ripe[block.name] or 0) + 1 end
    end
  end

  term.clear()
  term.setCursorPos(1, 1)
  if not next(total) then print("There are no crops nearby") end
  for name, count in pairs(total) do
    print(("%s: %d of %d are ripe"):format(name:gsub("minecraft:", ""), ripe[name] or 0, count))
  end
  sleep(10)
end
